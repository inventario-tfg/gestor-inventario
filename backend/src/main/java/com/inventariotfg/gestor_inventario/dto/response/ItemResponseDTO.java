package com.inventariotfg.gestor_inventario.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.inventariotfg.gestor_inventario.model.TipoItem;
import lombok.Builder;

@Builder
public record ItemResponseDTO (
    Integer id,
    String nombre,
    String descripcion,
    TipoItem tipo,
    Integer stock,
    Integer stockMinimo,
    @JsonInclude(JsonInclude.Include.NON_NULL) Integer unidadesTotales,
    @JsonInclude(JsonInclude.Include.NON_NULL) Integer unidadesDisponibles,
    FamiliaResponseDTO familia,
    UbicacionResponseDTO ubicacion
){}
