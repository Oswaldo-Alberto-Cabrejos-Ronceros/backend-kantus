package com.kantus.kantusbackend.sale.controller;

import com.kantus.kantusbackend.cashbox.entity.CashBox;
import com.kantus.kantusbackend.cashbox.enums.CashBoxStatus;
import com.kantus.kantusbackend.cashbox.repository.CashBoxRepository;
import com.kantus.kantusbackend.sale.repository.SaleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.DayOfWeek;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final SaleRepository saleRepository;
    private final CashBoxRepository cashBoxRepository;

    @Autowired
    public DashboardController(SaleRepository saleRepository,
                               CashBoxRepository cashBoxRepository) {
        this.saleRepository = saleRepository;
        this.cashBoxRepository = cashBoxRepository;
    }

    @GetMapping("/summary")
    public Map<String, Object> getSummary() {
        LocalDate today = LocalDate.now();

        // Rango de hoy
        LocalDateTime startOfDay  = today.atStartOfDay();
        LocalDateTime endOfDay    = today.atTime(LocalTime.MAX);

        // Rango de la semana (lunes → hoy)
        LocalDate monday          = today.with(DayOfWeek.MONDAY);
        LocalDateTime startOfWeek = monday.atStartOfDay();

        BigDecimal ventasHoy     = saleRepository.sumTotalByDateRange(startOfDay, endOfDay);
        BigDecimal ventasSemana  = saleRepository.sumTotalByDateRange(startOfWeek, endOfDay);
        Long       pedidosHoy    = saleRepository.countByDateRange(startOfDay, endOfDay);

        // Caja activa (primera ABIERTA más reciente)
        Optional<CashBox> activaCashBox = cashBoxRepository.findFirstByStatusOrderByOpeningTimeDesc(CashBoxStatus.ABIERTA);
        BigDecimal efectivoEnCaja    = activaCashBox.map(CashBox::getCurrentBalance).orElse(BigDecimal.ZERO);
        BigDecimal totalRecaudadoCaja = activaCashBox.map(CashBox::getCollectedSales).orElse(BigDecimal.ZERO);
        String     nombreCaja        = activaCashBox.map(CashBox::getName).orElse(null);

        Map<String, Object> summary = new HashMap<>();
        summary.put("ventasHoy",          ventasHoy);
        summary.put("ventasSemana",        ventasSemana);
        summary.put("pedidosHoy",         pedidosHoy);
        summary.put("efectivoEnCaja",     efectivoEnCaja);
        summary.put("totalRecaudadoCaja", totalRecaudadoCaja);
        summary.put("cajaActiva",         nombreCaja);
        return summary;
    }

    /** Datos para el gráfico: ventas diarias en el rango indicado */
    @GetMapping("/chart")
    public List<Map<String, Object>> getChart(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {

        LocalDateTime start = startDate.atStartOfDay();
        LocalDateTime end   = endDate.atTime(LocalTime.MAX);

        List<Object[]> rows = saleRepository.sumByDay(start, end);
        List<Map<String, Object>> result = new ArrayList<>();
        for (Object[] row : rows) {
            Map<String, Object> point = new HashMap<>();
            point.put("date",  row[0].toString());
            point.put("total", row[1]);
            result.add(point);
        }
        return result;
    }
}
