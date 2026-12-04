package com.tecsup.categoria;

import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class CategoriaController {
    @GetMapping("/api/categorias")
    public List<Map<String, Object>> listar() {
        return List.of(
            Map.of("id", 1, "nombre", "Tecnología"),
            Map.of("id", 2, "nombre", "Accesorios")
        );
    }
}
