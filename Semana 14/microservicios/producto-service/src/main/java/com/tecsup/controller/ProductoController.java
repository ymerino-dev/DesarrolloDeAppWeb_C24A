package com.tecsup.controller;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
@RestController
@RequestMapping("/api/productos")
public class ProductoController {
    @Value("${demo.delay-ms:10000}") private long delayMs;
    @GetMapping("/{id}")
    public Map<String, Object> obtener(@PathVariable Long id) throws InterruptedException {
        Thread.sleep(delayMs);
        return Map.of("id", id, "nombre", "Laptop", "precio", 2500, "servicio", "producto-service", "demoraMs", delayMs);
    }
}
