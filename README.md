# Desarrollo de Aplicaciones Web C24A

Repositorio académico del curso **Desarrollo de Aplicaciones Web**. El material se organiza por semana e incluye laboratorios y proyectos del curso.

## Contenido por semana

| Semana | Contenido |
|---|---|
| 01–07 | Material de las primeras semanas. |
| 08 | Laboratorio de API de Productos y CRUD de Categorías. [Ver guía](Semana%2008/README.md). |
| 09 | Proyecto de la Semana 09. |
| 11 | Microservicios de Cliente, Producto y Pedido. |
| 12 | Evaluación de servidor de descubrimiento Eureka. |
| 13 | Arquitectura de microservicios con Gateway y servicios de dominio. [Ver documentación](Semana%2013/microservicios/README.md). |
| 14 | Config Server y patrones de resiliencia: Retry y Bulkhead en llamadas de Pedido a Cliente y Producto. [Abrir el laboratorio](Semana%2014/microservicios/README.md). |
| 15 | Observabilidad con Actuator, Prometheus y Grafana. [Abrir el laboratorio](Semana15/README.md). |

## Semana 14

El laboratorio autocontenido incluye Config Server, configuración centralizada por servicio, endpoints de demostración con demoras controladas y un servicio Pedido que integra Retry y Bulkhead. Las instrucciones de ejecución, verificación y evidencias están en [Semana 14/microservicios](Semana%2014/microservicios/README.md).

## Semana 15

La carpeta [`Semana15`](Semana15/README.md) agrega observabilidad a los microservicios y proporciona configuración para Prometheus y Grafana.

## Estructura

```text
DesarrolloDeAppWeb_C24A/
├── README.md
├── Semana 08/
├── Semana 09/
├── Semana 11/
├── Semana 12/
├── Semana 13/
├── Semana 14/
└── Semana15/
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
```

## Repositorio

[github.com/ymerino-dev/DesarrolloDeAppWeb_C24A](https://github.com/ymerino-dev/DesarrolloDeAppWeb_C24A)
