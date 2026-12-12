package com.inventariotfg.gestor_inventario.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * Ítem del catálogo: un consumible (con stock) o una herramienta (sin stock propio).
 */
@Entity
@Table(name = "item")
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Item {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, length = 120)
    private String nombre;

    @Column(length = 255)
    private String descripcion;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TipoItem tipo;

    /** Muchos ítems pertenecen a una familia. Obligatoria. */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "familia_id", nullable = false)
    private Familia familia;

    /** Muchos ítems pueden estar en una ubicación. Opcional. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ubicacion_id")
    private Ubicacion ubicacion;

    /** Cantidad disponible. Obligatorio en consumibles; null en herramientas. */
    @Column
    private Integer stock;

    @Builder.Default
    @Column(name = "stock_minimo", nullable = false)
    private Integer stockMinimo = 0;

    public void actualizar(
        String nombre,
        String descripcion,
        TipoItem tipo,
        Familia familia,
        Ubicacion ubicacion,
        Integer stock,
        Integer stockMinimo
    ) {
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.tipo = tipo;
        this.familia = familia;
        this.ubicacion = ubicacion;
        this.stock = stock;
        this.stockMinimo = (stockMinimo != null) ? stockMinimo : 0;
    }
}
