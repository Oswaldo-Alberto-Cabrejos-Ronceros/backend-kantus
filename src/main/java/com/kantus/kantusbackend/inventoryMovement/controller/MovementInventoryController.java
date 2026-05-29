package com.kantus.kantusbackend.inventoryMovement.controller;

import com.kantus.kantusbackend.inventoryMovement.dto.InventoryReportResponse;
import com.kantus.kantusbackend.inventoryMovement.dto.MovementInventoryRequest;
import com.kantus.kantusbackend.inventoryMovement.dto.MovementInventoryResponse;
import com.kantus.kantusbackend.inventoryMovement.enums.MovementTypeInventory;
import com.kantus.kantusbackend.inventoryMovement.service.IMovementInventoryService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/inventory-movements")
public class MovementInventoryController {

    private final IMovementInventoryService movementService;

    @Autowired
    public MovementInventoryController(IMovementInventoryService movementService) {
        this.movementService = movementService;
    }

    @GetMapping
    public Page<MovementInventoryResponse> getMovements(
            @RequestParam(required = false) Integer productId,
            @RequestParam(required = false) MovementTypeInventory tipo,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return movementService.searchMovements(productId, tipo, startDate, endDate, page, size);
    }

    @GetMapping("/{id}")
    public MovementInventoryResponse getMovementById(@PathVariable Integer id) {
        return movementService.getMovementById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MovementInventoryResponse addMovement(@Valid @RequestBody MovementInventoryRequest request) {
        return movementService.addMovement(request);
    }

    @GetMapping("/report")
    public InventoryReportResponse getReport(@RequestParam(defaultValue = "weekly") String period) {
        return movementService.generateReport(period);
    }
}
