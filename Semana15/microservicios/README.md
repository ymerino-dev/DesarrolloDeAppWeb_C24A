# Semana 14: Config Server y resiliencia

Laboratorio de configuración centralizada y patrones de resiliencia con Spring Boot 3.5.16, Spring Cloud 2025.0.3 Config y Resilience4j. El proyecto es autocontenido y usa `config-repo/` como backend nativo local del Config Server, por lo que no requiere publicar credenciales ni crear otro repositorio Git.

## Componentes y puertos

| Servicio | Puerto | Función |
|---|---:|---|
| `config-server` | 8888 | Sirve la configuración YAML centralizada desde `config-repo/`. |
| `cliente-service` | 8081 | Endpoint de cliente con demora simulada de 5 segundos. |
| `producto-service` | 8083 | Endpoint de producto con demora simulada de 10 segundos. |
| `pedido-service` | 8084 | Consulta Cliente con Retry y Producto con Bulkhead. |

## Requisitos

- Java 17
- Maven 3.6.3 o superior
- Puertos 8081, 8083, 8084 y 8888 disponibles

## Ejecución

Abre una terminal en `Semana 14/microservicios` y ejecuta cada comando en una terminal diferente. Maven descarga las dependencias la primera vez.

```powershell
cd config-server
mvn spring-boot:run
```

```powershell
cd cliente-service
mvn spring-boot:run
```

```powershell
cd producto-service
mvn spring-boot:run
```

```powershell
cd pedido-service
mvn spring-boot:run
```

Inicia primero Config Server y espera a que indique que escucha en el puerto 8888. Luego puedes arrancar los otros servicios. Cada servicio consulta su configuración al iniciar.

## Verificar configuración centralizada

- [Cliente, perfil default](http://localhost:8888/cliente-service/default)
- [Producto, perfil default](http://localhost:8888/producto-service/default)
- [Pedido, perfil default](http://localhost:8888/pedido-service/default)

Los puertos y demoras están definidos en `config-repo/*.yml`. También se incluyen archivos `*-dev.yml` y `*-prod.yml`; selecciona un perfil con `$env:SPRING_PROFILES_ACTIVE="dev"` antes de iniciar el servicio.

## Probar los endpoints

```powershell
Invoke-RestMethod http://localhost:8081/api/clientes/1
Invoke-RestMethod http://localhost:8083/api/productos/1
Invoke-RestMethod http://localhost:8084/api/pedidos
```

`GET /api/pedidos` invoca ambos servicios. La respuesta incluye el estado y datos retornados por cada dependencia; con ambos servicios activos, las demoras permiten observar la llamada normal.

## Patrones de resiliencia

### Retry para Cliente

`ResilienciaService.obtenerCliente` reintenta errores de comunicación hasta 3 intentos, con 1 segundo entre intentos, y el Circuit Breaker abre el circuito cuando la tasa de error alcanza el umbral configurado. Si el servicio falla, devuelve `FALLBACK_RETRY`; el circuito vuelve a permitir llamadas después de 10 segundos. Para observarlo, detén `cliente-service` y vuelve a consultar `/api/pedidos`; revisa los mensajes `Intentando consultar cliente-service` y `Fallback Retry` en la consola de `pedido-service`.

### Bulkhead para Producto

`ResilienciaService.obtenerProducto` limita la consulta a dos llamadas simultáneas y no espera por un cupo libre. Además, el Circuit Breaker abre el circuito cuando detecta fallas repetidas. Abre varias terminales y ejecuta en paralelo `Invoke-RestMethod http://localhost:8084/api/pedidos`. Las llamadas que excedan el límite reciben `FALLBACK_BULKHEAD`; la consola de Pedido muestra `Consultando producto-service` y el mensaje de fallback. Las que obtienen cupo esperan la demora configurada de 10 segundos.

## Evidencias para el informe

1. Captura del JSON en `/cliente-service/default`, `/producto-service/default` y `/pedido-service/default`.
2. Captura de `GET /api/pedidos` con Cliente y Producto activos.
3. Detén Cliente, repite la consulta y captura `FALLBACK_RETRY` junto a las líneas `Intentando consultar cliente-service` y `Fallback Retry` en la consola de Pedido.
4. Lanza varias solicitudes concurrentes de Pedido y captura `FALLBACK_BULKHEAD` y el mensaje de fallback en la consola de Pedido.
5. Las capturas obtenidas al ejecutar estos escenarios están adjuntas en la sección «Capturas de evidencia».

## Capturas de evidencia

Las siguientes imágenes corresponden a respuestas HTTP y logs obtenidos al ejecutar los servicios localmente el 2 de diciembre de 2026. Se presentan con formato legible para el informe; los JSON y extractos de consola de respaldo también están en `Semana 14/evidencias/`.

### Config Server

![Respuesta real de Config Server para pedido-service](../evidencias/01-config-server.png)

### Pedido con Cliente y Producto disponibles

![GET /api/pedidos responde con ambos servicios disponibles](../evidencias/02-pedido-normal.png)

### Retry al detener Cliente

![Tres intentos de Retry, fallback y respuesta de Pedido](../evidencias/03-retry-fallback.png)

### Bulkhead con solicitudes concurrentes

![Dos llamadas concurrentes aceptadas y la tercera controlada por Bulkhead](../evidencias/04-bulkhead-concurrencia.png)

### Demoras simuladas

![Cliente demora cinco segundos y Producto diez segundos](../evidencias/05-demoras-servicios.png)

### Código de resiliencia

![Implementación de Retry, Bulkhead y métodos fallback](../evidencias/06-codigo-patrones.png)

### Archivos de configuración

![Importación de Config Server y parámetros centralizados](../evidencias/07-configuracion.png)

## Retry y Bulkhead

Retry repite una operación que falla de forma transitoria; resulta útil ante cortes breves, pero agrega latencia y carga, por lo que debe limitarse a errores recuperables y a un número pequeño de intentos. Bulkhead restringe cuántas operaciones concurrentes consumen recursos; resulta útil ante lentitud o alta carga para evitar que una dependencia monopolice el servicio. Se pueden combinar con límites de tiempo y Circuit Breaker en aplicaciones productivas.

## Conclusiones sugeridas

1. Config Server permite administrar parámetros compartidos sin duplicarlos en cada servicio.
2. Los perfiles separan valores de desarrollo y producción.
3. Retry mejora la recuperación ante errores temporales, a costa de latencia adicional.
4. Bulkhead limita el impacto de la saturación mediante aislamiento de concurrencia.
5. Los fallbacks mantienen una respuesta controlada y hacen visible la degradación parcial del sistema.

## Estructura

```text
Semana 14/
├── evidencias/
└── microservicios/
    ├── config-server/
    ├── config-repo/
    ├── cliente-service/
    ├── producto-service/
    └── pedido-service/
```
