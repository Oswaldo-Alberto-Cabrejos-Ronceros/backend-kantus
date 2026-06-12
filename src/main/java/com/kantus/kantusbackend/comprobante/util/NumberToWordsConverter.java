package com.kantus.kantusbackend.comprobante.util;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Convierte un monto a su representación en letras al estilo de los comprobantes
 * peruanos, p. ej. {@code "SON: CINCUENTA Y UNO CON 00/100 SOLES"}.
 * Soporta la parte entera hasta cientos de millones, suficiente para ventas.
 */
public final class NumberToWordsConverter {

    private static final String[] UNIDADES = {
            "", "UNO", "DOS", "TRES", "CUATRO", "CINCO", "SEIS", "SIETE", "OCHO", "NUEVE",
            "DIEZ", "ONCE", "DOCE", "TRECE", "CATORCE", "QUINCE", "DIECISEIS", "DIECISIETE",
            "DIECIOCHO", "DIECINUEVE", "VEINTE", "VEINTIUNO", "VEINTIDOS", "VEINTITRES",
            "VEINTICUATRO", "VEINTICINCO", "VEINTISEIS", "VEINTISIETE", "VEINTIOCHO", "VEINTINUEVE"
    };
    private static final String[] DECENAS = {
            "", "", "", "TREINTA", "CUARENTA", "CINCUENTA", "SESENTA", "SETENTA", "OCHENTA", "NOVENTA"
    };
    private static final String[] CENTENAS = {
            "", "CIENTO", "DOSCIENTOS", "TRESCIENTOS", "CUATROCIENTOS", "QUINIENTOS",
            "SEISCIENTOS", "SETECIENTOS", "OCHOCIENTOS", "NOVECIENTOS"
    };

    private NumberToWordsConverter() {
    }

    /** Devuelve la leyenda completa: {@code "SON: <letras> CON XX/100 SOLES"}. */
    public static String toSoles(BigDecimal amount) {
        BigDecimal value = amount == null ? BigDecimal.ZERO : amount;
        long entero = value.setScale(0, RoundingMode.DOWN).longValueExact();
        int centavos = value.subtract(BigDecimal.valueOf(entero))
                .movePointRight(2)
                .setScale(0, RoundingMode.HALF_UP)
                .intValueExact();

        String letras = convertir(entero);
        return "SON: " + letras + " CON " + String.format("%02d", centavos) + "/100 SOLES";
    }

    private static String convertir(long n) {
        if (n == 0) return "CERO";

        StringBuilder sb = new StringBuilder();
        long millones = n / 1_000_000;
        long miles = (n % 1_000_000) / 1000;
        long resto = n % 1000;

        if (millones > 0) {
            if (millones == 1) {
                sb.append("UN MILLON ");
            } else {
                sb.append(apocope(convertirCientos(millones))).append(" MILLONES ");
            }
        }
        if (miles > 0) {
            if (miles == 1) {
                sb.append("MIL ");
            } else {
                sb.append(apocope(convertirCientos(miles))).append(" MIL ");
            }
        }
        if (resto > 0) {
            sb.append(convertirCientos(resto));
        }
        return sb.toString().trim();
    }

    private static String convertirCientos(long n) {
        StringBuilder sb = new StringBuilder();
        int centenas = (int) (n / 100);
        int resto = (int) (n % 100);

        if (centenas > 0) {
            if (centenas == 1 && resto == 0) {
                sb.append("CIEN");
            } else {
                sb.append(CENTENAS[centenas]);
            }
            if (resto > 0) sb.append(" ");
        }
        if (resto > 0) {
            sb.append(convertirDecenas(resto));
        }
        return sb.toString();
    }

    private static String convertirDecenas(int n) {
        if (n <= 29) return UNIDADES[n];
        int decena = n / 10;
        int unidad = n % 10;
        return unidad == 0 ? DECENAS[decena] : DECENAS[decena] + " Y " + UNIDADES[unidad];
    }

    /** "UNO"/"VEINTIUNO" → "UN"/"VEINTIUN" antes de MIL/MILLONES. */
    private static String apocope(String text) {
        return text.endsWith("UNO") ? text.substring(0, text.length() - 1) : text;
    }
}
