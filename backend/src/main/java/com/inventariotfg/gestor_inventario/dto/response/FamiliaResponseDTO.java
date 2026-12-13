package com.inventariotfg.gestor_inventario.dto.response;

import lombok.Builder;

@Builder
public record FamiliaResponseDTO(
    Integer id,
    String nombre
){}
