package com.tecsup.controller;
import com.tecsup.dto.ServicioRespuesta;
import com.tecsup.service.ResilienciaService;
import java.util.Map;
import org.springframework.web.bind.annotation.*;
@RestController
@RequestMapping("/api/pedidos")
public class PedidoController {
    private final ResilienciaService resiliencia;
    public PedidoController(ResilienciaService resiliencia) { this.resiliencia = resiliencia; }
    @GetMapping
    public Map<String, Object> listar() { return Map.of("idPedido", 1, "idCliente", 1, "idProducto", 1, "total", 2500, "cliente", resiliencia.obtenerCliente(1L), "producto", resiliencia.obtenerProducto(1L)); }
    @GetMapping("/{id}")
    public Map<String, Object> buscar(@PathVariable Long id) {
        ServicioRespuesta cliente = resiliencia.obtenerCliente(id);
        ServicioRespuesta producto = resiliencia.obtenerProducto(id);
        return Map.of("idPedido", id, "cliente", cliente, "producto", producto);
    }
}
