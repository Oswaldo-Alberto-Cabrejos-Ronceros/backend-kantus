package com.kantus.kantusbackend.inventoryMovement.service;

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
    public Page<MovementInventoryResponse> searchMovements(Integer productId, MovementTypeInventory tipo, LocalDateTime startDate, LocalDateTime endDate, int page, int size) {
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

        if (movement.getTipo() == MovementTypeInventory.ENTRADA) {
            product.setCantidad(product.getCantidad() + movement.getCantidad());
        } else {
            if (product.getCantidad() < movement.getCantidad()) {
                throw new IllegalArgumentException("Stock insuficiente para realizar la salida");
            }
            product.setCantidad(product.getCantidad() - movement.getCantidad());
        }

        productInventoryRepository.save(product);
        return movementMapper.toResponse(movementRepository.save(movement));
    }

    @Override
    @Transactional(readOnly = true)
    public InventoryReportResponse generateReport(String period) {
        LocalDate today = LocalDate.now();
        LocalDate startDate;

        switch (period.toLowerCase()) {
            case "weekly":
                startDate = today.minusWeeks(1);
                break;
            case "monthly":
                startDate = today.minusMonths(1);
                break;
            case "quarterly":
                startDate = today.minusMonths(3);
                break;
            case "yearly":
                startDate = today.minusYears(1);
                break;
            default:
                startDate = today.minusWeeks(1);
                period = "weekly";
        }

        LocalDateTime startDateTime = startDate.atStartOfDay();
        LocalDateTime endDateTime = today.atTime(LocalTime.MAX);

        // Conteos generales
        Integer totalEntradas = movementRepository.countEntradasInRange(startDateTime, endDateTime);
        Integer totalSalidas = movementRepository.countSalidasInRange(startDateTime, endDateTime);
        Integer cantidadEntradas = movementRepository.sumCantidadEntradasInRange(startDateTime, endDateTime);
        Integer cantidadSalidas = movementRepository.sumCantidadSalidasInRange(startDateTime, endDateTime);

        // Productos totales activos
        List<ProductInventory> allProducts = productInventoryRepository.findAllWithRelations();
        int totalProducts = (int) allProducts.stream().filter(ProductInventory::getStatus).count();

        // Alertas
        int lowStockCount = productInventoryRepository.findLowStock().size();
        int expiringCount = productInventoryRepository.findExpiringSoon(today, today.plusDays(7)).size();
        int expiredCount = productInventoryRepository.findExpired(today).size();

        // Top movimientos por producto
        List<MovementInventory> movements = movementRepository.findByDateRange(startDateTime, endDateTime);
        Map<Integer, List<MovementInventory>> byProduct = movements.stream()
                .collect(Collectors.groupingBy(m -> m.getProductInventory().getId()));

        List<InventoryReportResponse.MovementSummary> topMovements = byProduct.entrySet().stream()
                .map(entry -> {
                    List<MovementInventory> movs = entry.getValue();
                    String productName = movs.get(0).getProductInventory().getName();
                    int entradas = movs.stream()
                            .filter(m -> m.getTipo() == MovementTypeInventory.ENTRADA)
                            .mapToInt(MovementInventory::getCantidad).sum();
                    int salidas = movs.stream()
                            .filter(m -> m.getTipo() == MovementTypeInventory.SALIDA)
                            .mapToInt(MovementInventory::getCantidad).sum();
                    return new InventoryReportResponse.MovementSummary(entry.getKey(), productName, entradas, salidas);
                })
                .sorted((a, b) -> (b.getTotalEntradas() + b.getTotalSalidas()) - (a.getTotalEntradas() + a.getTotalSalidas()))
                .limit(10)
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
        report.setLowStockCount(lowStockCount);
        report.setExpiringCount(expiringCount);
        report.setExpiredCount(expiredCount);
        report.setTopMovements(topMovements);

        return report;
    }
}
