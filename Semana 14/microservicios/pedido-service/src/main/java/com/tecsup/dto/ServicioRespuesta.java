package com.tecsup.dto;
import java.util.Map;
public record ServicioRespuesta(String estado, Map<String, Object> datos, String detalle) { }
