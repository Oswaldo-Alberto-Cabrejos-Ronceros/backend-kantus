package com.kantus.kantusbackend.sale.controller;

import com.kantus.kantusbackend.sale.dto.SaleResponse;
import com.kantus.kantusbackend.sale.service.ISaleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

// Future: /api/v1/dashboard
@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final ISaleService saleService;

    @Autowired
    public DashboardController(ISaleService saleService) {
        this.saleService = saleService;
    }

    @GetMapping("/summary")
    public Map<String, Object> getSummary() {
        Map<String, Object> summary = new HashMap<>();
        // Mock data for now, would be replaced by actual queries
        summary.put("ventasHoy", 1520.50);
        summary.put("pedidosPendientes", 5);
        summary.put("mesasOcupadas", 3);
        summary.put("productosBajoStock", 2);
        return summary;
    }

    @GetMapping("/latest-sales")
    public List<SaleResponse> getLatestSales() {
        Page<SaleResponse> page = saleService.searchSales(null, null, null, null, 0, 5);
        return page.getContent();
    }
}
