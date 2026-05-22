package com.kantus.kantusbackend.comprobante.service;

import com.kantus.kantusbackend.comprobante.dto.ComprobanteResponse;
import com.kantus.kantusbackend.comprobante.entity.Comprobante;

import java.util.Optional;

public interface IComprobanteService {
    ComprobanteResponse getById(Integer id);
    Optional<ComprobanteResponse> getBySaleCode(String saleCode);
    Optional<ComprobanteResponse> getByOrderCode(String orderCode);
    String getHtmlView(Integer id);
    /** Devuelve HTML view por order code, o empty si no existe comprobante para ese pedido */
    Optional<String> getHtmlViewByOrderCode(String orderCode);
    Comprobante save(Comprobante comprobante);
}
