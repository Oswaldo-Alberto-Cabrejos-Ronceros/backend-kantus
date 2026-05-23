package com.kantus.kantusbackend.table.controller;

import com.kantus.kantusbackend.table.dto.RestaurantTableRequest;
import com.kantus.kantusbackend.table.dto.RestaurantTableResponse;
import com.kantus.kantusbackend.table.service.IRestaurantTableService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// Future: /api/v1/tables
@RestController
@RequestMapping("/api/tables")
public class RestaurantTableController {

    private final IRestaurantTableService tableService;

    @Autowired
    public RestaurantTableController(IRestaurantTableService tableService) {
        this.tableService = tableService;
    }

    @GetMapping
    public List<RestaurantTableResponse> getAllTables() {
        return tableService.getAllTables();
    }

    @GetMapping("/search")
    public Page<RestaurantTableResponse> searchTables(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Boolean status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return tableService.searchTables(name, status, page, size);
    }

    @GetMapping("/{id}")
    public RestaurantTableResponse getTableById(@PathVariable Integer id) {
        return tableService.getTableById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RestaurantTableResponse createTable(@Valid @RequestBody RestaurantTableRequest request) {
        return tableService.createTable(request);
    }

    @PutMapping("/{id}")
    public RestaurantTableResponse updateTable(@PathVariable Integer id, @Valid @RequestBody RestaurantTableRequest request) {
        return tableService.updateTable(id, request);
    }

    @PatchMapping("/{id}/activate")
    public void activateTable(@PathVariable Integer id) {
        tableService.activateTable(id);
    }

    @PatchMapping("/{id}/deactivate")
    public void deactivateTable(@PathVariable Integer id) {
        tableService.deactivateTable(id);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteTable(@PathVariable Integer id) {
        tableService.deleteTable(id);
    }

    @PatchMapping("/{id}/occupy")
    public void occupyTable(@PathVariable Integer id) {
        tableService.occupyTable(id);
    }

    @PatchMapping("/{id}/free")
    public void freeTable(@PathVariable Integer id) {
        tableService.freeTable(id);
    }
}
