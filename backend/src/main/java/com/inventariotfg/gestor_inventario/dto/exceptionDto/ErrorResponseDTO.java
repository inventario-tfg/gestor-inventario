package com.inventariotfg.gestor_inventario.dto.exceptionDto;

public record ErrorResponseDTO (
    int status,
    String mensaje
){}
