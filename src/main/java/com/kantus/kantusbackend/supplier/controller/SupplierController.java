package com.kantus.kantusbackend.supplier.controller;

import com.kantus.kantusbackend.supplier.dto.SupplierRequest;
import com.kantus.kantusbackend.supplier.dto.SupplierResponse;
import com.kantus.kantusbackend.supplier.service.ISupplierService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// Future: /api/v1/suppliers
@RestController
@RequestMapping("/api/suppliers")
public class SupplierController {

    private final ISupplierService supplierService;

    @Autowired
    public SupplierController(ISupplierService supplierService) {
        this.supplierService = supplierService;
    }

    @GetMapping
    public List<SupplierResponse> getAllSuppliers() {
        return supplierService.getAllSuppliers();
    }

    @GetMapping("/search")
    public Page<SupplierResponse> searchSuppliers(
            @RequestParam(value = "nombre", required = false) String name,
            @RequestParam(value = "estado", required = false) Boolean status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return supplierService.searchSuppliers(name, status, page, size);
    }

    @GetMapping("/{id}")
    public SupplierResponse getSupplierById(@PathVariable Integer id) {
        return supplierService.getSupplierById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SupplierResponse createSupplier(@Valid @RequestBody SupplierRequest request) {
        return supplierService.createSupplier(request);
    }

    @PutMapping("/{id}")
    public SupplierResponse updateSupplier(@PathVariable Integer id, @Valid @RequestBody SupplierRequest request) {
        return supplierService.updateSupplier(id, request);
    }

    @PatchMapping("/{id}/activate")
    public void activateSupplier(@PathVariable Integer id) {
        supplierService.activateSupplier(id);
    }

    @PatchMapping("/{id}/deactivate")
    public void deactivateSupplier(@PathVariable Integer id) {
        supplierService.deactivateSupplier(id);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteSupplier(@PathVariable Integer id) {
        supplierService.deleteSupplier(id);
    }
}
