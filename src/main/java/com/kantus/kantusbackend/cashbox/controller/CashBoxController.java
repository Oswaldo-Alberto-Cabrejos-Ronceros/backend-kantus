package com.kantus.kantusbackend.cashbox.controller;

import com.kantus.kantusbackend.cashbox.dto.CashBoxRequest;
import com.kantus.kantusbackend.cashbox.dto.CashBoxResponse;
import com.kantus.kantusbackend.cashbox.dto.CloseCashboxRequest;
import com.kantus.kantusbackend.cashbox.dto.MovementCashboxRequest;
import com.kantus.kantusbackend.cashbox.dto.MovementCashboxResponse;
import com.kantus.kantusbackend.cashbox.enums.CashBoxStatus;
import com.kantus.kantusbackend.cashbox.service.ICashBoxService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

// Future: /api/v1/cashboxes
@RestController
@RequestMapping("/api/cashboxes")
public class CashBoxController {

    private final ICashBoxService cashBoxService;

    @Autowired
    public CashBoxController(ICashBoxService cashBoxService) {
        this.cashBoxService = cashBoxService;
    }

    @GetMapping
    public Page<CashBoxResponse> getCashBoxes(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) CashBoxStatus status,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return cashBoxService.searchCashBoxes(name, status, startDate, endDate, page, size);
    }

    @GetMapping("/{id}")
    public CashBoxResponse getCashBoxById(@PathVariable Integer id) {
        return cashBoxService.getCashBoxById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CashBoxResponse openCashBox(@Valid @RequestBody CashBoxRequest request) {
        return cashBoxService.openCashBox(request);
    }

    @PatchMapping("/{id}/close")
    public CashBoxResponse closeCashBox(@PathVariable Integer id,
                                        @RequestBody(required = false) CloseCashboxRequest request) {
        return cashBoxService.closeCashBox(id, request);
    }

    @PostMapping("/movements")
    @ResponseStatus(HttpStatus.CREATED)
    public MovementCashboxResponse addMovement(@Valid @RequestBody MovementCashboxRequest request) {
        return cashBoxService.addMovement(request);
    }

    @GetMapping("/{id}/movements")
    public Page<MovementCashboxResponse> getMovements(
            @PathVariable Integer id,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return cashBoxService.getMovementsByCashBoxIdPaginated(id, page, size);
    }

    @GetMapping("/employee/{employeeId}/latest")
    public CashBoxResponse getLatestCashBoxByEmployeeId(@PathVariable Long employeeId) {
        return cashBoxService.getLatestCashBoxByEmployeeId(employeeId);
    }

    @GetMapping("/employee/{employeeId}")
    public Page<CashBoxResponse> getCashBoxesByEmployeeId(
            @PathVariable Long employeeId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return cashBoxService.getCashBoxesByEmployeeIdPaginated(employeeId, page, size);
    }
}
