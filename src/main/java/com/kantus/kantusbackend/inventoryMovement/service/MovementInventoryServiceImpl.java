package com.kantus.kantusbackend.inventoryMovement.service;

import com.kantus.kantusbackend.config.exception.ResourceNotFoundException;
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

import java.time.LocalDateTime;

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
}
