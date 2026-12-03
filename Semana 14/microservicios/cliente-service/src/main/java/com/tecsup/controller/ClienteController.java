package com.tecsup.controller;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
@RestController
@RequestMapping("/api/clientes")
public class ClienteController {
    @Value("${demo.delay-ms:5000}") private long delayMs;
    @GetMapping("/{id}")
    public Map<String, Object> obtener(@PathVariable Long id) throws InterruptedException {
        Thread.sleep(delayMs);
        return Map.of("id", id, "nombre", "Ana Merino", "servicio", "cliente-service", "demoraMs", delayMs);
    }
}
