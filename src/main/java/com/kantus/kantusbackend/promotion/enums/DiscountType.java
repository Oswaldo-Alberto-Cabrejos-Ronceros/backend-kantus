package com.kantus.kantusbackend.promotion.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

/**
 * Tipo de descuento aplicable a un producto.
 * <p>
 * Se persiste como STRING ({@code PORCENTAJE} / {@code PRECIO}) pero se serializa
 * hacia/desde el frontend en minúsculas ({@code "porcentaje"} / {@code "precio"})
 * para respetar el contrato acordado con la app web.
 */
public enum DiscountType {
    PORCENTAJE("porcentaje"),
    PRECIO("precio");

    private final String value;

    DiscountType(String value) {
        this.value = value;
    }

    @JsonValue
    public String getValue() {
        return value;
    }

    @JsonCreator
    public static DiscountType fromValue(String raw) {
        if (raw == null) {
            return null;
        }
        for (DiscountType type : values()) {
            if (type.value.equalsIgnoreCase(raw) || type.name().equalsIgnoreCase(raw)) {
                return type;
            }
        }
        throw new IllegalArgumentException("Tipo de descuento inválido: " + raw);
    }
}
