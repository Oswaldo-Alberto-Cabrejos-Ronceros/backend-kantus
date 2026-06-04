package com.kantus.kantusbackend.servicerequest.enums;

/**
 * Tipos de solicitud de servicio disponibles en el sistema.
 * Agregar aquí un nuevo tipo es suficiente para extender el flujo a otro módulo.
 */
public enum ServiceRequestType {
    /** Cocinero propone cambiar los ingredientes/cantidades de una receta */
    RECIPE_CHANGE,

    /**
     * Futuro: solicitud de reposición de inventario.
     * Cualquier rol puede pedir que se compre más de un insumo.
     */
    RESTOCK_REQUEST,

    /**
     * Futuro: mozo o cajero solicita autorización para aplicar un descuento
     * especial a un cliente (queja, cortesía, etc.).
     */
    SPECIAL_DISCOUNT,

    /**
     * Futuro: propuesta de cambio de precio en la carta del menú.
     */
    PRICE_ADJUSTMENT
}
