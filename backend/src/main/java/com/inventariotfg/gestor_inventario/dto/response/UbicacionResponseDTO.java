package com.inventariotfg.gestor_inventario.dto.response;

import lombok.Builder;

@Builder
public record UbicacionResponseDTO(
    Integer id,
    String nombre
){}
