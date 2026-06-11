package com.kantus.kantusbackend.inventoryMovement.service;

import com.kantus.kantusbackend.config.exception.BusinessLogicException;
import com.kantus.kantusbackend.config.exception.ResourceNotFoundException;
import com.kantus.kantusbackend.inventoryMovement.dto.InventoryReportResponse;
import com.kantus.kantusbackend.inventoryMovement.dto.MovementInventoryRequest;
import com.kantus.kantusbackend.inventoryMovement.dto.MovementInventoryResponse;
import com.kantus.kantusbackend.inventoryMovement.entity.MovementInventory;
import com.kantus.kantusbackend.inventoryMovement.enums.MovementTypeInventory;
import com.kantus.kantusbackend.inventoryMovement.mapper.MovementInventoryMapper;
import com.kantus.kantusbackend.inventoryMovement.repository.MovementInventoryRepository;
import com.kantus.kantusbackend.productInventory.entity.ProductInventory;
import com.kantus.kantusbackend.productInventory.repository.ProductInventoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class MovementInventoryServiceImpl implements IMovementInventoryService {

    private final MovementInventoryRepository movementRepository;
    private final ProductInventoryRepository productInventoryRepository;
    private final MovementInventoryMapper movementMapper;

    @Autowired
    public MovementInventoryServiceImpl(MovementInventoryRepository movementRepository,
                                        ProductInventoryRepository productInventoryRepository,
                                        MovementInventoryMapper movementMapper) {
        this.movementRepository = movementRepository;
        this.productInventoryRepository = productInventoryRepository;
        this.movementMapper = movementMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public MovementInventoryResponse getMovementById(Integer id) {
        MovementInventory movement = movementRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Movimiento no encontrado"));
        return movementMapper.toResponse(movement);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<MovementInventoryResponse> searchMovements(Integer productId, MovementTypeInventory tipo,
                                                           LocalDateTime startDate, LocalDateTime endDate,
                                                           int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("fecha").descending());
        return movementRepository.findMovementsWithFilters(productId, tipo, startDate, endDate, pageable)
                .map(movementMapper::toResponse);
    }

    @Override
    @Transactional
    public MovementInventoryResponse addMovement(MovementInventoryRequest request) {
        ProductInventory product = productInventoryRepository.findById(request.getProductInventoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Producto de inventario no encontrado"));

        MovementInventory movement = movementMapper.toEntity(request);
        movement.setProductInventory(product);
        movement.setFecha(LocalDateTime.now());

        applyStockChange(product, movement.getTipo(), movement.getCantidad());

        // Si es una ENTRADA y se envió nueva fecha de vencimiento, actualizar el lote
        if (movement.getTipo() == MovementTypeInventory.ENTRADA && request.getFechaVencimiento() != null) {
            product.setFechaVencimiento(request.getFechaVencimiento());
        }

        productInventoryRepository.save(product);
        return movementMapper.toResponse(movementRepository.save(movement));
    }

    /**
     * Aplica el cambio de stock según el tipo de movimiento.
     * ENTRADA suma; SALIDA, SALIDA_VENTA y MERMA restan (validando stock disponible).
     */
    public void applyStockChange(ProductInventory product, MovementTypeInventory tipo, BigDecimal cantidad) {
        applyStockChange(product, tipo, cantidad, false);
    }

    /**
     * Variante con {@code allowNegative}: las ventas descuentan el consumo aunque
     * el stock quede en negativo, para que el movimiento siempre quede registrado
     * y el admin vea el déficit como alerta en inventario. Los movimientos manuales
     * (SALIDA, MERMA) siguen validando el stock disponible.
     */
    public void applyStockChange(ProductInventory product, MovementTypeInventory tipo,
                                 BigDecimal cantidad, boolean allowNegative) {
        if (tipo == MovementTypeInventory.ENTRADA) {
            product.setCantidad(product.getCantidad().add(cantidad));
        } else {
            if (!allowNegative && product.getCantidad().compareTo(cantidad) < 0) {
                throw new BusinessLogicException(
                        "Stock insuficiente para '" + product.getName() + "'. Disponible: "
                        + product.getCantidad() + ", requerido: " + cantidad);
            }
            product.setCantidad(product.getCantidad().subtract(cantidad));
        }
    }

    @Override
    @Transactional(readOnly = true)
    public InventoryReportResponse generateReport(String period) {
        LocalDate today = LocalDate.now();
        LocalDate startDate;

        switch (period.toLowerCase()) {
            case "weekly":   startDate = today.minusWeeks(1);  break;
            case "monthly":  startDate = today.minusMonths(1); break;
            case "quarterly":startDate = today.minusMonths(3); break;
            case "yearly":   startDate = today.minusYears(1);  break;
            default:         startDate = today.minusWeeks(1);  period = "weekly";
        }

        LocalDateTime startDateTime = startDate.atStartOfDay();
        LocalDateTime endDateTime   = today.atTime(LocalTime.MAX);

        Integer totalEntradas       = movementRepository.countEntradasInRange(startDateTime, endDateTime);
        Integer totalSalidas        = movementRepository.countSalidasInRange(startDateTime, endDateTime);
        Integer totalMermas         = movementRepository.countMermasInRange(startDateTime, endDateTime);
        BigDecimal cantidadEntradas = movementRepository.sumCantidadEntradasInRange(startDateTime, endDateTime);
        BigDecimal cantidadSalidas  = movementRepository.sumCantidadSalidasInRange(startDateTime, endDateTime);
        BigDecimal cantidadMermas   = movementRepository.sumCantidadMermasInRange(startDateTime, endDateTime);

        List<ProductInventory> allProducts = productInventoryRepository.findAllWithRelations();
        int totalProducts = (int) allProducts.stream().filter(ProductInventory::getStatus).count();

        int lowStockCount  = productInventoryRepository.findLowStock().size();
        int expiringCount  = productInventoryRepository.findExpiringSoon(today, today.plusDays(7)).size();
        int expiredCount   = productInventoryRepository.findExpired(today).size();

        List<MovementInventory> movements = movementRepository.findByDateRange(startDateTime, endDateTime);

        // ── Top movimientos por producto ──────────────────────────────────────
        Map<Integer, List<MovementInventory>> byProduct = movements.stream()
                .collect(Collectors.groupingBy(m -> m.getProductInventory().getId()));

        List<InventoryReportResponse.MovementSummary> topMovements = byProduct.entrySet().stream()
                .map(entry -> {
                    List<MovementInventory> movs = entry.getValue();
                    String productName = movs.get(0).getProductInventory().getName();
                    int ent = movs.stream().filter(m -> m.getTipo() == MovementTypeInventory.ENTRADA)
                            .mapToInt(m -> m.getCantidad().intValue()).sum();
                    int sal = movs.stream().filter(m -> m.getTipo() != MovementTypeInventory.ENTRADA)
                            .mapToInt(m -> m.getCantidad().intValue()).sum();
                    return new InventoryReportResponse.MovementSummary(entry.getKey(), productName, ent, sal);
                })
                .sorted((a, b) -> (b.getTotalEntradas() + b.getTotalSalidas()) - (a.getTotalEntradas() + a.getTotalSalidas()))
                .limit(10)
                .collect(Collectors.toList());

        // ── Resumen por categoría ─────────────────────────────────────────────
        Map<String, List<MovementInventory>> byCategory = movements.stream()
                .collect(Collectors.groupingBy(m -> {
                    String cat = m.getProductInventory().getCategoryInventory() != null
                            ? m.getProductInventory().getCategoryInventory().getName() : "Sin categoría";
                    return cat;
                }));

        List<InventoryReportResponse.CategorySummary> byCategoryList = byCategory.entrySet().stream()
                .map(entry -> {
                    List<MovementInventory> movs = entry.getValue();
                    int ent   = (int) movs.stream().filter(m -> m.getTipo() == MovementTypeInventory.ENTRADA).count();
                    int sal   = (int) movs.stream().filter(m -> m.getTipo() != MovementTypeInventory.ENTRADA && m.getTipo() != MovementTypeInventory.MERMA).count();
                    int mer   = (int) movs.stream().filter(m -> m.getTipo() == MovementTypeInventory.MERMA).count();
                    BigDecimal cantEnt = movs.stream().filter(m -> m.getTipo() == MovementTypeInventory.ENTRADA)
                            .map(MovementInventory::getCantidad).reduce(BigDecimal.ZERO, BigDecimal::add);
                    BigDecimal cantMer = movs.stream().filter(m -> m.getTipo() == MovementTypeInventory.MERMA)
                            .map(MovementInventory::getCantidad).reduce(BigDecimal.ZERO, BigDecimal::add);
                    return new InventoryReportResponse.CategorySummary(entry.getKey(), ent, sal, mer, cantEnt, cantMer);
                })
                .sorted((a, b) -> a.getCategoryName().compareTo(b.getCategoryName()))
                .collect(Collectors.toList());

        // ── Resumen por proveedor ─────────────────────────────────────────────
        Map<String, List<MovementInventory>> bySupplier = movements.stream()
                .filter(m -> m.getTipo() == MovementTypeInventory.ENTRADA)
                .collect(Collectors.groupingBy(m -> {
                    String sup = m.getProductInventory().getSupplier() != null
                            ? m.getProductInventory().getSupplier().getName() : "Sin proveedor";
                    return sup;
                }));

        List<InventoryReportResponse.SupplierSummary> bySupplierList = bySupplier.entrySet().stream()
                .map(entry -> {
                    List<MovementInventory> movs = entry.getValue();
                    int ent = movs.size();
                    BigDecimal cant = movs.stream().map(MovementInventory::getCantidad)
                            .reduce(BigDecimal.ZERO, BigDecimal::add);
                    return new InventoryReportResponse.SupplierSummary(entry.getKey(), ent, cant);
                })
                .sorted((a, b) -> b.getCantidadEntradas().compareTo(a.getCantidadEntradas()))
                .collect(Collectors.toList());

        InventoryReportResponse report = new InventoryReportResponse();
        report.setStartDate(startDate);
        report.setEndDate(today);
        report.setPeriod(period);
        report.setTotalProducts(totalProducts);
        report.setTotalEntradas(totalEntradas);
        report.setTotalSalidas(totalSalidas);
        report.setCantidadEntradas(cantidadEntradas);
        report.setCantidadSalidas(cantidadSalidas);
        report.setTotalMermas(totalMermas);
        report.setCantidadMermas(cantidadMermas);
        report.setLowStockCount(lowStockCount);
        report.setExpiringCount(expiringCount);
        report.setExpiredCount(expiredCount);
        report.setTopMovements(topMovements);
        report.setByCategory(byCategoryList);
        report.setBySupplier(bySupplierList);

        return report;
    }
}
