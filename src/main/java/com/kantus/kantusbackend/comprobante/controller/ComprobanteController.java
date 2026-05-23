package com.kantus.kantusbackend.comprobante.controller;

import com.kantus.kantusbackend.comprobante.dto.ComprobanteResponse;
import com.kantus.kantusbackend.comprobante.service.IComprobanteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

// Future: /api/v1/comprobantes
@RestController
@RequestMapping("/api/comprobantes")
public class ComprobanteController {

    private final IComprobanteService comprobanteService;

    @Autowired
    public ComprobanteController(IComprobanteService comprobanteService) {
        this.comprobanteService = comprobanteService;
    }

    @GetMapping("/{id}")
    public ResponseEntity<ComprobanteResponse> getById(@PathVariable Integer id) {
        return ResponseEntity.ok(comprobanteService.getById(id));
    }

    @GetMapping("/by-sale/{saleCode}")
    public ResponseEntity<ComprobanteResponse> getBySaleCode(@PathVariable String saleCode) {
        return comprobanteService.getBySaleCode(saleCode)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/by-order/{orderCode}")
    public ResponseEntity<ComprobanteResponse> getByOrderCode(@PathVariable String orderCode) {
        return comprobanteService.getByOrderCode(orderCode)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /** Vista HTML accesible sin autenticación — útil para compartir el comprobante al cliente */
    @GetMapping(value = "/by-order/{orderCode}/view", produces = MediaType.TEXT_HTML_VALUE)
    public ResponseEntity<String> getViewByOrderCode(@PathVariable String orderCode) {
        return comprobanteService.getHtmlViewByOrderCode(orderCode)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /** Devuelve HTML imprimible — el navegador puede imprimirlo como PDF con Ctrl+P */
    @GetMapping(value = "/{id}/view", produces = MediaType.TEXT_HTML_VALUE)
    public ResponseEntity<String> getView(@PathVariable Integer id) {
        return ResponseEntity.ok(comprobanteService.getHtmlView(id));
    }
}
