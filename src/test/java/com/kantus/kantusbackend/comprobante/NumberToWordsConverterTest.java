package com.kantus.kantusbackend.comprobante;

import com.kantus.kantusbackend.comprobante.util.NumberToWordsConverter;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

class NumberToWordsConverterTest {

    @Test
    void convierteMontosTipicosDeVenta() {
        assertEquals("SON: CINCUENTA Y UNO CON 00/100 SOLES",
                NumberToWordsConverter.toSoles(new BigDecimal("51.00")));
        assertEquals("SON: CIEN CON 50/100 SOLES",
                NumberToWordsConverter.toSoles(new BigDecimal("100.50")));
        assertEquals("SON: CERO CON 00/100 SOLES",
                NumberToWordsConverter.toSoles(BigDecimal.ZERO));
        assertEquals("SON: DOSCIENTOS QUINCE CON 90/100 SOLES",
                NumberToWordsConverter.toSoles(new BigDecimal("215.90")));
        assertEquals("SON: MIL DOSCIENTOS TREINTA Y CUATRO CON 56/100 SOLES",
                NumberToWordsConverter.toSoles(new BigDecimal("1234.56")));
        assertEquals("SON: VEINTIUN MIL CON 00/100 SOLES",
                NumberToWordsConverter.toSoles(new BigDecimal("21000.00")));
    }
}
