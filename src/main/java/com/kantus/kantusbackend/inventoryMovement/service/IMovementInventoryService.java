package com.kantus.kantusbackend.inventoryMovement.service;

import com.kantus.kantusbackend.inventoryMovement.dto.InventoryReportResponse;
import com.kantus.kantusbackend.inventoryMovement.dto.MovementInventoryRequest;
import com.kantus.kantusbackend.inventoryMovement.dto.MovementInventoryResponse;
import com.kantus.kantusbackend.inventoryMovement.enums.MovementTypeInventory;
import org.springframework.data.domain.Page;

import java.time.LocalDateTime;

public interface IMovementInventoryService {
    MovementInventoryResponse getMovementById(Integer id);
    Page<MovementInventoryResponse> searchMovements(Integer productId, MovementTypeInventory tipo, LocalDateTime startDate, LocalDateTime endDate, int page, int size);
    MovementInventoryResponse addMovement(MovementInventoryRequest request);
    InventoryReportResponse generateReport(String period);
}
