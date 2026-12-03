package com.tecsup.service;
import com.tecsup.dto.ServicioRespuesta;
import io.github.resilience4j.bulkhead.annotation.Bulkhead;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
@Service
public class ResilienciaService {
    private final RestClient restClient;
    @Value("${servicios.cliente-url}") private String clienteUrl;
    @Value("${servicios.producto-url}") private String productoUrl;
    public ResilienciaService(RestClient.Builder builder) { this.restClient = builder.build(); }
    @Retry(name = "clienteRetry", fallbackMethod = "clienteFallback")
    @CircuitBreaker(name = "clienteCircuitBreaker", fallbackMethod = "clienteFallback")
    public ServicioRespuesta obtenerCliente(Long id) {
        System.out.println("Intentando consultar cliente-service, id=" + id);
        Map<?, ?> body = restClient.get().uri(clienteUrl + "/api/clientes/{id}", id).retrieve().body(Map.class);
        return new ServicioRespuesta("OK", (Map<String, Object>) body, "Consulta de cliente completada");
    }
    public ServicioRespuesta clienteFallback(Long id, Throwable ex) {
        System.out.println("Fallback Retry para cliente-service: " + ex.getClass().getSimpleName());
        return new ServicioRespuesta("FALLBACK_RETRY", Map.of("id", id), "Cliente no disponible después de los reintentos: " + ex.getClass().getSimpleName());
    }
    @Bulkhead(name = "productoBulkhead", fallbackMethod = "productoFallback")
    @CircuitBreaker(name = "productoCircuitBreaker", fallbackMethod = "productoFallback")
    public ServicioRespuesta obtenerProducto(Long id) {
        System.out.println("Consultando producto-service, id=" + id);
        Map<?, ?> body = restClient.get().uri(productoUrl + "/api/productos/{id}", id).retrieve().body(Map.class);
        return new ServicioRespuesta("OK", (Map<String, Object>) body, "Consulta de producto completada");
    }
    public ServicioRespuesta productoFallback(Long id, Throwable ex) {
        System.out.println("Fallback Bulkhead/Circuit Breaker para producto-service: " + ex.getClass().getSimpleName());
        return new ServicioRespuesta("FALLBACK_BULKHEAD", Map.of("id", id), "Capacidad de consultas de producto ocupada o servicio no disponible: " + ex.getClass().getSimpleName());
    }
}
