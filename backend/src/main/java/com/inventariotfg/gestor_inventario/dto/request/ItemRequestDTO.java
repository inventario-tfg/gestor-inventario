package com.inventariotfg.gestor_inventario.dto.request;

import com.inventariotfg.gestor_inventario.model.TipoItem;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ItemRequestDTO (
    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 120, message = "El nombre no puede superar los 120 caracteres")
    String nombre,

    @Size(max = 255, message = "La descripción no puede superar los 255 caracteres")
    String descripcion,

    @NotNull(message = "El tipo es obligatorio (CONSUMIBLE o HERRAMIENTA)")
    TipoItem tipo,

    @NotNull(message = "La familia es obligatoria")
    Integer familiaId,

    Integer ubicacionId,

    @Min(value = 0, message = "El stock no puede ser negativo")
    Integer stock,

    @Min(value = 0, message = "El stock mínimo no puede ser negativo")
    Integer stockMinimo
){}
