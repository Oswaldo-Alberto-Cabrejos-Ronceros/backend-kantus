package com.kantus.kantusbackend.comprobante.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.kantus.kantusbackend.comprobante.dto.ComprobanteResponse;
import com.kantus.kantusbackend.comprobante.entity.Comprobante;
import com.kantus.kantusbackend.comprobante.enums.ComprobanteType;
import com.kantus.kantusbackend.comprobante.repository.ComprobanteRepository;
import com.kantus.kantusbackend.config.exception.ResourceNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class ComprobanteServiceImpl implements IComprobanteService {

    private final ComprobanteRepository comprobanteRepository;
    // Instancia local — evita dependencia del bean Jackson autoconfigured
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Autowired
    public ComprobanteServiceImpl(ComprobanteRepository comprobanteRepository) {
        this.comprobanteRepository = comprobanteRepository;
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

        // Parse items JSON
        StringBuilder itemsHtml = new StringBuilder();
        try {
            List<Map<String, Object>> items = objectMapper.readValue(
                    c.getItemsJson(), new TypeReference<>() {});
            for (Map<String, Object> item : items) {
                String nombre    = String.valueOf(item.get("nombre"));
                String cantidad  = String.valueOf(item.get("cantidad"));
                String precioU   = formatMoney(new BigDecimal(String.valueOf(item.get("precioUnit"))));
                String subtotal  = formatMoney(new BigDecimal(String.valueOf(item.get("subtotal"))));
                itemsHtml.append("<tr>")
                         .append("<td>").append(escapeHtml(nombre)).append("</td>")
                         .append("<td style='text-align:center'>").append(cantidad).append("</td>")
                         .append("<td style='text-align:right'>").append(precioU).append("</td>")
                         .append("<td style='text-align:right'>").append(subtotal).append("</td>")
                         .append("</tr>");
            }
        } catch (Exception e) {
            itemsHtml.append("<tr><td colspan='4'>Error al leer ítems</td></tr>");
        }

        String totalFormatted = formatMoney(c.getTotal());

        return """
<!DOCTYPE html>
<html lang="es">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>%s - %s</title>
  <style>
    * { box-sizing: border-box; margin: 0; padding: 0; }
    body { font-family: 'Courier New', Courier, monospace; font-size: 13px; background: #f5f5f5; display: flex; justify-content: center; padding: 20px; }
    .receipt { background: #fff; width: 320px; padding: 20px; border: 1px solid #ddd; border-radius: 4px; }
    .header { text-align: center; border-bottom: 2px dashed #333; padding-bottom: 12px; margin-bottom: 12px; }
    .header h1 { font-size: 16px; letter-spacing: 2px; }
    .header h2 { font-size: 13px; font-weight: normal; margin-top: 4px; }
    .section { margin-bottom: 10px; }
    .section label { font-size: 10px; color: #666; text-transform: uppercase; letter-spacing: 1px; }
    .section p { font-size: 13px; margin-top: 2px; }
    table { width: 100%%; border-collapse: collapse; margin: 10px 0; font-size: 12px; }
    thead tr { border-bottom: 1px solid #333; }
    th { padding: 4px 2px; font-size: 10px; text-transform: uppercase; }
    td { padding: 4px 2px; vertical-align: top; }
    .total-row { border-top: 2px dashed #333; margin-top: 10px; padding-top: 10px; display: flex; justify-content: space-between; font-size: 16px; font-weight: bold; }
    .footer { text-align: center; margin-top: 14px; font-size: 10px; color: #888; border-top: 1px dashed #ccc; padding-top: 10px; }
    @media print {
      body { background: white; padding: 0; }
      .receipt { border: none; box-shadow: none; }
      .no-print { display: none; }
    }
  </style>
</head>
<body>
  <div class="receipt">
    <div class="header">
      <h1>KANTUS</h1>
      <h2>%s</h2>
      <p style="font-size:11px; margin-top:6px; color:#555;">%s</p>
    </div>

    <div class="section">
      <label>%s del cliente</label>
      <p>%s</p>
    </div>
    <div class="section">
      <label>%s</label>
      <p>%s</p>
    </div>
    <div class="section">
      <label>Código de pedido</label>
      <p>%s</p>
    </div>
    <div class="section">
      <label>Código de venta</label>
      <p>%s</p>
    </div>
    <div class="section">
      <label>Método de pago</label>
      <p>%s</p>
    </div>

    <table>
      <thead>
        <tr>
          <th style="text-align:left">Producto</th>
          <th>Cant.</th>
          <th style="text-align:right">P/U</th>
          <th style="text-align:right">Total</th>
        </tr>
      </thead>
      <tbody>
        %s
      </tbody>
    </table>

    <div class="total-row">
      <span>TOTAL</span>
      <span>S/ %s</span>
    </div>

    <div class="footer">
      <p>Cobrado por: %s</p>
      <p style="margin-top:6px;">¡Gracias por su visita!</p>
      <p style="margin-top:4px; font-size:9px;">Este documento es una representación impresa de su comprobante electrónico</p>
    </div>

    <div class="no-print" style="margin-top:16px; text-align:center;">
      <button onclick="window.print()" style="padding:8px 20px; background:#333; color:white; border:none; border-radius:4px; cursor:pointer; font-size:13px;">🖨 Imprimir</button>
    </div>
  </div>
</body>
</html>
""".formatted(
                tipoLabel, c.getSaleCode(),
                tipoLabel, fecha,
                docLabel, escapeHtml(c.getClienteNombre()),
                docLabel, escapeHtml(c.getClienteDocumento()),
                escapeHtml(c.getOrderCode()),
                escapeHtml(c.getSaleCode()),
                c.getMetodoPago(),
                itemsHtml.toString(),
                totalFormatted,
                escapeHtml(c.getCobradoPor())
        );
    }

    private String formatMoney(BigDecimal value) {
        return String.format("%.2f", value);
    }

    private String escapeHtml(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;");
    }
}
