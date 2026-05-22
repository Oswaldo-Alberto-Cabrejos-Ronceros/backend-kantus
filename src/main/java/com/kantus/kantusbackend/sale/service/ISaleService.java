package com.kantus.kantusbackend.sale.service;

import com.kantus.kantusbackend.sale.dto.SaleRequest;
import com.kantus.kantusbackend.sale.dto.SaleResponse;
import com.kantus.kantusbackend.sale.dto.SaleSummaryDto;
import com.kantus.kantusbackend.sale.enums.PaymentMethod;
import org.springframework.data.domain.Page;

import java.time.LocalDateTime;

public interface ISaleService {
    SaleResponse getSaleById(Integer id);
    Page<SaleResponse> searchSales(PaymentMethod metodo, LocalDateTime startDate, LocalDateTime endDate, String codigo, int page, int size);
    SaleResponse createSale(SaleRequest request);
    java.util.List<SaleSummaryDto> getLatestSales(Integer limit);
}
