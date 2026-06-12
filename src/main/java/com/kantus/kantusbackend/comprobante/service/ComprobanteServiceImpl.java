package com.kantus.kantusbackend.comprobante.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;
import com.kantus.kantusbackend.comprobante.config.ComprobanteProperties;
import com.kantus.kantusbackend.comprobante.dto.ComprobanteRequest;
import com.kantus.kantusbackend.comprobante.dto.ComprobanteResponse;
import com.kantus.kantusbackend.comprobante.dto.SaleItemDto;
import com.kantus.kantusbackend.comprobante.entity.Comprobante;
import com.kantus.kantusbackend.comprobante.enums.ComprobanteType;
import com.kantus.kantusbackend.comprobante.repository.ComprobanteRepository;
import com.kantus.kantusbackend.comprobante.util.NumberToWordsConverter;
import com.kantus.kantusbackend.config.exception.ResourceNotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Base64;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Slf4j
@Service
public class ComprobanteServiceImpl implements IComprobanteService {

    private static final String EFECTIVO = "EFECTIVO";

    private final ComprobanteRepository comprobanteRepository;
    private final ObjectMapper objectMapper;
    private final TemplateEngine templateEngine;
    private final ComprobanteProperties properties;

    @Autowired
    public ComprobanteServiceImpl(ComprobanteRepository comprobanteRepository,
                                  ObjectMapper objectMapper,
                                  TemplateEngine templateEngine,
                                  ComprobanteProperties properties) {
        this.comprobanteRepository = comprobanteRepository;
        this.objectMapper = objectMapper;
        this.templateEngine = templateEngine;
        this.properties = properties;
    }

    @Override
    @Transactional(readOnly = true)
    public ComprobanteResponse getById(Integer id) {
        Comprobante c = comprobanteRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Comprobante no encontrado"));
        return toResponse(c);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<ComprobanteResponse> getBySaleCode(String saleCode) {
        return comprobanteRepository.findBySaleCode(saleCode).map(this::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<ComprobanteResponse> getByOrderCode(String orderCode) {
        return comprobanteRepository.findByOrderCode(orderCode).map(this::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<String> getHtmlViewByOrderCode(String orderCode) {
        return comprobanteRepository.findByOrderCode(orderCode).map(this::buildHtml);
    }

    @Override
    @Transactional(readOnly = true)
    public String getHtmlView(Integer id) {
        Comprobante c = comprobanteRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Comprobante no encontrado"));
        return buildHtml(c);
    }

    @Override
    @Transactional
    public Comprobante save(Comprobante comprobante) {
        return comprobanteRepository.save(comprobante);
    }

    @Override
    @Transactional
    public Optional<Integer> createForSale(ComprobanteRequest cr, String orderCode, String saleCode,
                                           BigDecimal total, String paymentMethodName, String cobradoPor,
                                           List<SaleItemDto> items, BigDecimal montoRecibido) {
        try {
            Comprobante comprobante = new Comprobante();
            comprobante.setTipo(cr.getTipo());
            comprobante.setClienteNombre(cr.getClienteNombre());
            comprobante.setClienteDocumento(cr.getClienteDocumento());
            comprobante.setOrderCode(orderCode);
            comprobante.setSaleCode(saleCode);
            comprobante.setTotal(total);
            comprobante.setMetodoPago(paymentMethodName);
            comprobante.setCobradoPor(cobradoPor);
            comprobante.setFechaEmision(LocalDateTime.now());

            // Serie + correlativo (estándar SUNAT). El correlativo es secuencial por serie.
            String serie = cr.getTipo() == ComprobanteType.FACTURA
                    ? properties.getSerie().getFactura()
                    : properties.getSerie().getBoleta();
            comprobante.setSerie(serie);
            comprobante.setCorrelativo(comprobanteRepository.findMaxCorrelativoBySerie(serie) + 1);

            // Vuelto: solo para pago en efectivo con monto entregado válido.
            if (EFECTIVO.equalsIgnoreCase(paymentMethodName) && montoRecibido != null) {
                comprobante.setMontoRecibido(montoRecibido);
                BigDecimal vuelto = montoRecibido.subtract(total);
                comprobante.setVuelto(vuelto.max(BigDecimal.ZERO).setScale(2, RoundingMode.HALF_UP));
            }

            List<Map<String, Object>> itemMaps = new ArrayList<>();
            for (SaleItemDto item : items) {
                Map<String, Object> itemMap = new HashMap<>();
                itemMap.put("nombre", item.getName());
                itemMap.put("cantidad", item.getQuantity());
                itemMap.put("precioUnit", item.getUnitPrice());
                itemMap.put("subtotal", item.getUnitPrice().multiply(BigDecimal.valueOf(item.getQuantity())));
                itemMaps.add(itemMap);
            }
            comprobante.setItemsJson(objectMapper.writeValueAsString(itemMaps));

            Comprobante saved = comprobanteRepository.save(comprobante);
            return Optional.of(saved.getId());
        } catch (Exception e) {
            log.error("Error al generar comprobante para venta {}: {}", saleCode, e.getMessage(), e);
            return Optional.empty();
        }
    }

    // ─── helpers ─────────────────────────────────────────────────────────────

    private ComprobanteResponse toResponse(Comprobante c) {
        ComprobanteResponse r = new ComprobanteResponse();
        r.setId(c.getId());
        r.setTipo(c.getTipo());
        r.setNumeroComprobante(formatNumero(c));
        r.setSerie(c.getSerie());
        r.setCorrelativo(c.getCorrelativo());
        r.setClienteNombre(c.getClienteNombre());
        r.setClienteDocumento(c.getClienteDocumento());
        r.setOrderCode(c.getOrderCode());
        r.setSaleCode(c.getSaleCode());
        r.setTotal(c.getTotal());
        r.setMontoRecibido(c.getMontoRecibido());
        r.setVuelto(c.getVuelto());
        r.setItemsJson(c.getItemsJson());
        r.setMetodoPago(c.getMetodoPago());
        r.setCobradoPor(c.getCobradoPor());
        r.setFechaEmision(c.getFechaEmision());
        r.setViewUrl("/api/comprobantes/" + c.getId() + "/view");
        return r;
    }

    private String buildHtml(Comprobante c) {
        String tipoLabel = c.getTipo() == ComprobanteType.BOLETA
                ? "BOLETA DE VENTA ELECTRÓNICA" : "FACTURA ELECTRÓNICA";
        String docLabel = c.getTipo() == ComprobanteType.BOLETA ? "DNI" : "RUC";
        String fecha = c.getFechaEmision().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));

        List<Map<String, String>> items = parseItems(c.getItemsJson());

        // Desglose de IGV: el total YA INCLUYE IGV, así que se calcula la base hacia atrás.
        BigDecimal total = c.getTotal();
        BigDecimal opGravada = total.divide(BigDecimal.ONE.add(properties.getIgv()), 2, RoundingMode.HALF_UP);
        BigDecimal igv = total.subtract(opGravada);

        Context context = new Context();
        // Emisor
        context.setVariable("emisorRazonSocial", properties.getEmisor().getRazonSocial());
        context.setVariable("emisorRuc", properties.getEmisor().getRuc());
        context.setVariable("emisorDireccion", properties.getEmisor().getDireccion());
        // Comprobante
        context.setVariable("tipoLabel", tipoLabel);
        context.setVariable("numeroComprobante", formatNumero(c));
        context.setVariable("docLabel", docLabel);
        context.setVariable("fecha", fecha);
        context.setVariable("clienteNombre", c.getClienteNombre());
        context.setVariable("clienteDocumento", c.getClienteDocumento());
        context.setVariable("orderCode", c.getOrderCode());
        context.setVariable("saleCode", c.getSaleCode());
        context.setVariable("metodoPago", c.getMetodoPago());
        context.setVariable("items", items);
        // Totales
        context.setVariable("igvPorcentaje", properties.getIgv().multiply(new BigDecimal("100")).stripTrailingZeros().toPlainString());
        context.setVariable("opGravada", formatMoney(opGravada));
        context.setVariable("igv", formatMoney(igv));
        context.setVariable("total", formatMoney(total));
        context.setVariable("totalEnLetras", NumberToWordsConverter.toSoles(total));
        // Pago en efectivo
        boolean mostrarVuelto = c.getMontoRecibido() != null;
        context.setVariable("mostrarVuelto", mostrarVuelto);
        if (mostrarVuelto) {
            context.setVariable("montoRecibido", formatMoney(c.getMontoRecibido()));
            context.setVariable("vuelto", formatMoney(c.getVuelto() != null ? c.getVuelto() : BigDecimal.ZERO));
        }
        // QR de la representación impresa
        context.setVariable("qr", buildQr(c, igv));
        context.setVariable("cobradoPor", c.getCobradoPor());

        return templateEngine.process("comprobante", context);
    }

    @SuppressWarnings("unchecked")
    private List<Map<String, String>> parseItems(String itemsJson) {
        List<Map<String, String>> items = new ArrayList<>();
        try {
            List<Map<String, Object>> rawItems = objectMapper.readValue(itemsJson, new TypeReference<>() {});
            for (Map<String, Object> item : rawItems) {
                Map<String, String> row = new LinkedHashMap<>();
                row.put("nombre", String.valueOf(item.get("nombre")));
                row.put("cantidad", String.valueOf(item.get("cantidad")));
                row.put("precioUnit", formatMoney(new BigDecimal(String.valueOf(item.get("precioUnit")))));
                row.put("subtotal", formatMoney(new BigDecimal(String.valueOf(item.get("subtotal")))));
                items.add(row);
            }
        } catch (Exception ignored) {
            // items queda vacío — la plantilla muestra la fila de error
        }
        return items;
    }

    /** Número formateado tipo SUNAT: B001-00000123. Cae al saleCode si faltan datos (filas antiguas). */
    private String formatNumero(Comprobante c) {
        if (c.getSerie() == null || c.getCorrelativo() == null) {
            return c.getSaleCode();
        }
        return c.getSerie() + "-" + String.format("%08d", c.getCorrelativo());
    }

    /**
     * Genera el QR de la representación impresa con el formato estándar SUNAT:
     * RUC | tipoDoc | serie | correlativo | IGV | TOTAL | fecha | tipoDocCliente | nroDocCliente
     * Devuelve un data URI base64 listo para incrustar en {@code <img>}, o null si falla.
     */
    private String buildQr(Comprobante c, BigDecimal igv) {
        try {
            String tipoDoc = c.getTipo() == ComprobanteType.BOLETA ? "03" : "01";
            String content = String.join("|",
                    properties.getEmisor().getRuc(),
                    tipoDoc,
                    c.getSerie() == null ? "" : c.getSerie(),
                    c.getCorrelativo() == null ? "" : String.valueOf(c.getCorrelativo()),
                    igv.toPlainString(),
                    c.getTotal().toPlainString(),
                    c.getFechaEmision().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")),
                    tipoDocCliente(c.getClienteDocumento()),
                    c.getClienteDocumento());

            Map<EncodeHintType, Object> hints = new HashMap<>();
            hints.put(EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.M);
            hints.put(EncodeHintType.MARGIN, 1);

            BitMatrix matrix = new QRCodeWriter()
                    .encode(content, BarcodeFormat.QR_CODE, 160, 160, hints);
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            MatrixToImageWriter.writeToStream(matrix, "PNG", out);
            return "data:image/png;base64," + Base64.getEncoder().encodeToString(out.toByteArray());
        } catch (Exception e) {
            log.warn("No se pudo generar el QR del comprobante {}: {}", c.getSaleCode(), e.getMessage());
            return null;
        }
    }

    /** Código SUNAT del tipo de documento del cliente: 1=DNI, 6=RUC, 0=otros. */
    private String tipoDocCliente(String documento) {
        if (documento == null) return "0";
        return switch (documento.length()) {
            case 8 -> "1";
            case 11 -> "6";
            default -> "0";
        };
    }

    private String formatMoney(BigDecimal value) {
        return String.format("%.2f", value);
    }
}
