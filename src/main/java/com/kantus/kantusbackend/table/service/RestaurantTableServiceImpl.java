package com.kantus.kantusbackend.table.service;

import com.kantus.kantusbackend.config.exception.BusinessLogicException;
import com.kantus.kantusbackend.config.exception.DuplicateResourceException;
import com.kantus.kantusbackend.config.exception.ResourceNotFoundException;
import com.kantus.kantusbackend.table.dto.RestaurantTableRequest;
import com.kantus.kantusbackend.table.dto.RestaurantTableResponse;
import com.kantus.kantusbackend.table.entity.RestaurantTable;
import com.kantus.kantusbackend.table.mapper.RestaurantTableMapper;
import com.kantus.kantusbackend.table.repository.RestaurantTableRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class RestaurantTableServiceImpl implements IRestaurantTableService {

    private final RestaurantTableRepository tableRepository;
    private final RestaurantTableMapper tableMapper;

    @Autowired
    public RestaurantTableServiceImpl(RestaurantTableRepository tableRepository, RestaurantTableMapper tableMapper) {
        this.tableRepository = tableRepository;
        this.tableMapper = tableMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public RestaurantTableResponse getTableById(Integer id) {
        return tableRepository.findRestaurantTableResponseById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Mesa no encontrada"));
    }

    @Override
    @Transactional(readOnly = true)
    public List<RestaurantTableResponse> getAllTables() {
        return tableRepository.findAllRestaurantTableResponse();
    }

    @Override
    @Transactional(readOnly = true)
    public Page<RestaurantTableResponse> searchTables(String name, Boolean status, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("name").ascending());
        return tableRepository.findRestaurantTablesWithFilters(name, status, pageable);
    }

    @Override
    @Transactional
    public RestaurantTableResponse createTable(RestaurantTableRequest request) {
        if (tableRepository.existsByName(request.getName())) {
            throw new DuplicateResourceException("El nombre de la mesa ya existe");
        }

        RestaurantTable table = tableMapper.toEntity(request);
        table.setOccupied(false);
        table.setStatus(true);
        // Generación de QR puede ir aquí
        table.setQrUrl("https://kantus.com/qr/" + request.getName()); 
        return tableMapper.toResponse(tableRepository.save(table));
    }

    @Override
    @Transactional
    public RestaurantTableResponse updateTable(Integer id, RestaurantTableRequest request) {
        RestaurantTable table = tableRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Mesa no encontrada"));

        if (!table.getName().equals(request.getName()) && tableRepository.existsByName(request.getName())) {
            throw new DuplicateResourceException("El nombre de la mesa ya existe");
        }

        table.setName(request.getName());
        table.setCapacity(request.getCapacity());
        return tableMapper.toResponse(tableRepository.save(table));
    }

    @Override
    @Transactional(readOnly = true)
    public RestaurantTable getTableEntityById(Integer id) {
        return tableRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Mesa no encontrada"));
    }

    @Override
    @Transactional
    public void activateTable(Integer id) {
        RestaurantTable table = tableRepository.findById(id).orElseThrow();
        table.setStatus(true);
        tableRepository.save(table);
    }

    @Override
    @Transactional
    public void deactivateTable(Integer id) {
        RestaurantTable table = tableRepository.findById(id).orElseThrow();
        table.setStatus(false);
        tableRepository.save(table);
    }

    @Override
    @Transactional
    public void occupyTable(Integer id) {
        RestaurantTable table = tableRepository.findById(id).orElseThrow();
        table.setOccupied(true);
        tableRepository.save(table);
    }

    @Override
    @Transactional
    public void freeTable(Integer id) {
        RestaurantTable table = tableRepository.findById(id).orElseThrow();
        table.setOccupied(false);
        tableRepository.save(table);
    }

    @Override
    @Transactional
    public void deleteTable(Integer id) {
        RestaurantTable table = tableRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Mesa no encontrada"));
        if (Boolean.TRUE.equals(table.getOccupied())) {
            throw new BusinessLogicException("No se puede eliminar una mesa ocupada");
        }
        tableRepository.delete(table);
    }
}
