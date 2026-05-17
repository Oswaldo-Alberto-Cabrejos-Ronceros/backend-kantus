package com.kantus.kantusbackend.cashbox.service;

import com.kantus.kantusbackend.cashbox.dto.CashBoxRequest;
import com.kantus.kantusbackend.cashbox.dto.CashBoxResponse;
import com.kantus.kantusbackend.cashbox.dto.MovementCashboxRequest;
import com.kantus.kantusbackend.cashbox.dto.MovementCashboxResponse;
import com.kantus.kantusbackend.cashbox.entity.CashBox;
import com.kantus.kantusbackend.cashbox.entity.MovementCashbox;
import com.kantus.kantusbackend.cashbox.enums.CashBoxStatus;
import com.kantus.kantusbackend.cashbox.enums.MovementType;
import com.kantus.kantusbackend.cashbox.mapper.CashBoxMapper;
import com.kantus.kantusbackend.cashbox.repository.CashBoxRepository;
import com.kantus.kantusbackend.cashbox.repository.MovementCashboxRepository;
import com.kantus.kantusbackend.config.exception.DuplicateResourceException;
import com.kantus.kantusbackend.config.exception.ResourceNotFoundException;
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
import java.util.stream.Collectors;

@Service
public class CashBoxServiceImpl implements ICashBoxService {

    private final CashBoxRepository cashBoxRepository;
    private final MovementCashboxRepository movementRepository;
    private final CashBoxMapper cashBoxMapper;

    @Autowired
    public CashBoxServiceImpl(CashBoxRepository cashBoxRepository,
                              MovementCashboxRepository movementRepository,
                              CashBoxMapper cashBoxMapper) {
        this.cashBoxRepository = cashBoxRepository;
        this.movementRepository = movementRepository;
        this.cashBoxMapper = cashBoxMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public CashBoxResponse getCashBoxById(Integer id) {
        CashBox cashBox = cashBoxRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Caja no encontrada"));
        return cashBoxMapper.toResponse(cashBox);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<CashBoxResponse> searchCashBoxes(String name, CashBoxStatus status, LocalDateTime startDate, LocalDateTime endDate, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("openingTime").descending());
        return cashBoxRepository.findCashBoxesWithFilters(name, status, startDate, endDate, pageable)
                .map(cashBoxMapper::toResponse);
    }

    @Override
    @Transactional
    public CashBoxResponse openCashBox(CashBoxRequest request) {
        if (cashBoxRepository.existsByName(request.getName())) {
            throw new DuplicateResourceException("El nombre de la caja ya existe");
        }

        CashBox cashBox = cashBoxMapper.toEntity(request);
        cashBox.setStatus(CashBoxStatus.ABIERTA);
        cashBox.setOpeningTime(LocalDateTime.now());
        cashBox.setCurrentBalance(request.getOpeningAmount());
        cashBox.setCollectedSales(BigDecimal.ZERO);

        return cashBoxMapper.toResponse(cashBoxRepository.save(cashBox));
    }

    @Override
    @Transactional
    public CashBoxResponse closeCashBox(Integer id) {
        CashBox cashBox = cashBoxRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Caja no encontrada"));

        if (cashBox.getStatus() == CashBoxStatus.CERRADA) {
            throw new IllegalStateException("La caja ya está cerrada");
        }

        cashBox.setStatus(CashBoxStatus.CERRADA);
        cashBox.setClosingTime(LocalDateTime.now());

        return cashBoxMapper.toResponse(cashBoxRepository.save(cashBox));
    }

    @Override
    @Transactional
    public MovementCashboxResponse addMovement(MovementCashboxRequest request) {
        CashBox cashBox = cashBoxRepository.findById(request.getCashBoxId())
                .orElseThrow(() -> new ResourceNotFoundException("Caja no encontrada"));

        if (cashBox.getStatus() == CashBoxStatus.CERRADA) {
            throw new IllegalStateException("No se pueden agregar movimientos a una caja cerrada");
        }

        MovementCashbox movement = cashBoxMapper.toEntity(request);
        movement.setCashBox(cashBox);
        movement.setDia(LocalDate.now());
        movement.setHora(LocalTime.now());

        if (movement.getTipo() == MovementType.INGRESO) {
            cashBox.setCurrentBalance(cashBox.getCurrentBalance().add(movement.getMonto()));
        } else {
            cashBox.setCurrentBalance(cashBox.getCurrentBalance().subtract(movement.getMonto()));
        }

        cashBoxRepository.save(cashBox);
        return cashBoxMapper.toResponse(movementRepository.save(movement));
    }

    @Override
    @Transactional(readOnly = true)
    public List<MovementCashboxResponse> getMovementsByCashBoxId(Integer cashBoxId) {
        return movementRepository.findByCashBoxId(cashBoxId).stream()
                .map(cashBoxMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public Page<MovementCashboxResponse> getMovementsByCashBoxIdPaginated(Integer cashBoxId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("id").descending());
        return movementRepository.findByCashBoxId(cashBoxId, pageable)
                .map(cashBoxMapper::toResponse);
    }
}
