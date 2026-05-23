package com.kantus.kantusbackend.comprobante.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.kantus.kantusbackend.comprobante.dto.ComprobanteRequest;
import com.kantus.kantusbackend.comprobante.dto.ComprobanteResponse;
import com.kantus.kantusbackend.comprobante.dto.SaleItemDto;
import com.kantus.kantusbackend.comprobante.entity.Comprobante;
import com.kantus.kantusbackend.comprobante.enums.ComprobanteType;
import com.kantus.kantusbackend.comprobante.repository.ComprobanteRepository;
import com.kantus.kantusbackend.config.exception.ResourceNotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Slf4j
@Service
public class ComprobanteServiceImpl implements IComprobanteService {

    private final ComprobanteRepository comprobanteRepository;
    private final ObjectMapper objectMapper;
    private final TemplateEngine templateEngine;

    @Autowired
    public ComprobanteServiceImpl(ComprobanteRepository comprobanteRepository,
                                  ObjectMapper objectMapper,
                                  TemplateEngine templateEngine) {
        this.comprobanteRepository = comprobanteRepository;
        this.objectMapper = objectMapper;
        this.templateEngine = templateEngine;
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

    // ─── helpers ─────────────────────────────────────────────────────────────

    private ComprobanteResponse toResponse(Comprobante c) {
        ComprobanteResponse r = new ComprobanteResponse();
        r.setId(c.getId());
        r.setTipo(c.getTipo());
        r.setClienteNombre(c.getClienteNombre());
        r.setClienteDocumento(c.getClienteDocumento());
        r.setOrderCode(c.getOrderCode());
        r.setSaleCode(c.getSaleCode());
        r.setTotal(c.getTotal());
        r.setItemsJson(c.getItemsJson());
        r.setMetodoPago(c.getMetodoPago());
        r.setCobradoPor(c.getCobradoPor());
        r.setFechaEmision(c.getFechaEmision());
        r.setViewUrl("/api/comprobantes/" + c.getId() + "/view");
        return r;
    }

    @SuppressWarnings("unchecked")
    private String buildHtml(Comprobante c) {
        String tipoLabel = c.getTipo() == ComprobanteType.BOLETA ? "BOLETA DE VENTA" : "FACTURA";
        String docLabel  = c.getTipo() == ComprobanteType.BOLETA ? "DNI" : "RUC";
        String fecha     = c.getFechaEmision().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));

        List<Map<String, String>> items = new ArrayList<>();
        try {
            List<Map<String, Object>> rawItems = objectMapper.readValue(
                    c.getItemsJson(), new TypeReference<>() {});
            for (Map<String, Object> item : rawItems) {
                Map<String, String> row = new LinkedHashMap<>();
                row.put("nombre",    String.valueOf(item.get("nombre")));
                row.put("cantidad",  String.valueOf(item.get("cantidad")));
                row.put("precioUnit", formatMoney(new BigDecimal(String.valueOf(item.get("precioUnit")))));
                row.put("subtotal",  formatMoney(new BigDecimal(String.valueOf(item.get("subtotal")))));
                items.add(row);
            }
        } catch (Exception ignored) {
            // items stays empty — template renders the fallback error row
        }

        Context context = new Context();
        context.setVariable("tipoLabel",        tipoLabel);
        context.setVariable("docLabel",         docLabel);
        context.setVariable("fecha",            fecha);
        context.setVariable("clienteNombre",    c.getClienteNombre());
        context.setVariable("clienteDocumento", c.getClienteDocumento());
        context.setVariable("orderCode",        c.getOrderCode());
        context.setVariable("saleCode",         c.getSaleCode());
        context.setVariable("metodoPago",       c.getMetodoPago());
        context.setVariable("items",            items);
        context.setVariable("total",            formatMoney(c.getTotal()));
        context.setVariable("cobradoPor",       c.getCobradoPor());

        return templateEngine.process("comprobante", context);
    }

    @Override
    @Transactional
    public Optional<Integer> createForSale(ComprobanteRequest cr, String orderCode, String saleCode,
                                           BigDecimal total, String paymentMethodName, String cobradoPor,
                                           List<SaleItemDto> items) {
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

    private String formatMoney(BigDecimal value) {
        return String.format("%.2f", value);
    }
}
