package com.inventariotfg.gestor_inventario.model;

/**
 * Tipo de ítem del catálogo.
 * <ul>
 *   <li>CONSUMIBLE: se gasta y se controla por cantidad (stock).</li>
 *   <li>HERRAMIENTA: se identifica por unidad; su stock se calcula contando unidades.</li>
 * </ul>
 */
public enum TipoItem {
    CONSUMIBLE,
    HERRAMIENTA
}
