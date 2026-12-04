# Semana 15: Observabilidad con Actuator, Prometheus y Grafana

Implementación del laboratorio de observabilidad basada en los microservicios previos del repositorio. Incluye Config Server, Eureka, API Gateway, Cliente, Categoría, Producto y Pedido. Actuator y Micrometer Prometheus están configurados en los cuatro servicios de dominio.

## Componentes

| Componente | Puerto | Verificación |
|---|---:|---|
| Eureka Server | 8761 | http://localhost:8761 |
| API Gateway | 8080 | Rutas mediante Eureka |
| Config Server | 8888 | http://localhost:8888/producto-service/default |
| Cliente | 8081 | `/actuator/health`, `/actuator/metrics`, `/actuator/prometheus` |
| Categoría | 8082 | `/actuator/health`, `/actuator/metrics`, `/actuator/prometheus` |
| Producto | 8083 | `/actuator`, `/actuator/health`, `/actuator/metrics`, `/actuator/prometheus` |
| Pedido | 8084 | `/actuator/health`, `/actuator/metrics`, `/actuator/prometheus` |
| Prometheus | 9090 | http://localhost:9090/targets |
| Grafana | 3000 | http://localhost:3000 |

## Requisitos

- Java 17 y Maven 3.6.3+ para Spring.
- Docker Desktop con Docker Compose para Prometheus y Grafana.
- Puertos 3000, 8080–8084, 8761, 8888 y 9090 disponibles.

## Arranque

Ejecuta cada bloque en una terminal distinta. Los comandos son relativos a `Semana15/microservicios`. Inicia Eureka primero y Config Server después:

```powershell
cd eureka-server
mvn spring-boot:run
```

```powershell
cd config-server
mvn spring-boot:run
```

A continuación inicia los servicios de dominio:

```powershell
cd cliente-service
mvn spring-boot:run
```

```powershell
cd categoria-service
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

Por último, en otra terminal:

```powershell
cd gateway-service
mvn spring-boot:run
```

Producto, Cliente y Pedido leen sus puertos desde `config-repo/`; Categoría usa el puerto 8082 en su configuración local. Los servicios de dominio se registran en Eureka y Gateway habilita rutas dinámicas con formato `/nombre-servicio/**`.

Desde `Semana15/observabilidad` inicia el stack de métricas:

```powershell
docker compose up -d
```

Prometheus consulta `/actuator/prometheus` en los puertos 8081–8084. Grafana aprovisiona el datasource Prometheus y el dashboard **Semana 15 - Observabilidad de microservicios**.

## Comprobación práctica

```powershell
Invoke-RestMethod http://localhost:8083/actuator
Invoke-RestMethod http://localhost:8083/actuator/health
Invoke-RestMethod http://localhost:8083/actuator/metrics
(Invoke-WebRequest http://localhost:8083/actuator/prometheus).Content | Select-String 'jvm_memory_used_bytes|http_server_requests'
```

Repite health, metrics y prometheus para los puertos 8081, 8082 y 8084. En Prometheus, abre **Status → Targets** o `/targets`; los cuatro jobs deben aparecer `UP`. En Graph consulta `up`, `http_server_requests_seconds_count` o `jvm_memory_used_bytes`. En Grafana abre Dashboards → Observabilidad → Semana 15.

Genera tráfico con `http://localhost:8081/api/clientes/1`, `http://localhost:8082/api/categorias`, `http://localhost:8083/api/productos/1` y `http://localhost:8084/api/pedidos`.

Grafana inicia con `admin` / `admin`; cambia la contraseña si se expone fuera de localhost.

## Capturas para el informe

El entorno de trabajo no tiene Maven ni Docker instalados, por lo que no pude iniciar los servicios ni adjuntar capturas reales de runtime. No presento imágenes simuladas como si fueran resultados. Después de ejecutar la guía, guarda las capturas reales en `Semana15/evidencias/`:

- `01-actuator-health.png`: health UP de Producto.
- `02-actuator-prometheus.png`: métricas expuestas por Producto.
- `03-prometheus-targets.png`: los cuatro servicios en estado UP.
- `04-grafana-dashboard.png`: dashboard con datasource Prometheus.

## Conclusiones

1. Actuator ofrece endpoints uniformes para consultar salud, métricas y administración de una aplicación Spring Boot.
2. Micrometer adapta métricas de la aplicación al formato que Prometheus recolecta periódicamente.
3. Targets permite identificar servicios caídos o endpoints de métricas mal configurados.
4. Grafana facilita comparar tráfico, latencia y memoria de varios servicios en un solo dashboard.
5. La observabilidad distribuida acelera el diagnóstico y requiere instrumentación consistente y una exposición controlada de endpoints.

## Estructura

```text
Semana15/
├── evidencias/
├── microservicios/
│   ├── eureka-server/
│   ├── gateway-service/
│   ├── config-server/
│   ├── config-repo/
│   ├── cliente-service/
│   ├── categoria-service/
│   ├── producto-service/
│   └── pedido-service/
└── observabilidad/
    ├── docker-compose.yml
    ├── prometheus/prometheus.yml
    └── grafana/provisioning y dashboards/
```
