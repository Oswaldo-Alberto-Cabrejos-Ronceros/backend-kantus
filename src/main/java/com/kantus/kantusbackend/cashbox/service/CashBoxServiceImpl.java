package com.kantus.kantusbackend.cashbox.service;

import com.kantus.kantusbackend.cashbox.dto.CashBoxRequest;
import com.kantus.kantusbackend.cashbox.dto.CashBoxResponse;
import com.kantus.kantusbackend.cashbox.dto.CloseCashboxRequest;
import com.kantus.kantusbackend.cashbox.dto.MovementCashboxRequest;
import com.kantus.kantusbackend.cashbox.dto.MovementCashboxResponse;
import com.kantus.kantusbackend.cashbox.entity.CashBox;
import com.kantus.kantusbackend.cashbox.entity.MovementCashbox;
import com.kantus.kantusbackend.cashbox.enums.CashBoxStatus;
import com.kantus.kantusbackend.cashbox.enums.MovementType;
import com.kantus.kantusbackend.cashbox.mapper.CashBoxMapper;
import com.kantus.kantusbackend.cashbox.repository.CashBoxRepository;
import com.kantus.kantusbackend.cashbox.repository.MovementCashboxRepository;
import com.kantus.kantusbackend.config.exception.BusinessLogicException;
import com.kantus.kantusbackend.config.exception.ResourceNotFoundException;
import com.kantus.kantusbackend.employee.entity.Employee;
import com.kantus.kantusbackend.employee.repository.EmployeeRepository;
import com.kantus.kantusbackend.sale.enums.PaymentMethod;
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
    private final EmployeeRepository employeeRepository;

    @Autowired
    public CashBoxServiceImpl(CashBoxRepository cashBoxRepository,
                              MovementCashboxRepository movementRepository,
                              CashBoxMapper cashBoxMapper,
                              EmployeeRepository employeeRepository) {
        this.cashBoxRepository = cashBoxRepository;
        this.movementRepository = movementRepository;
        this.cashBoxMapper = cashBoxMapper;
        this.employeeRepository = employeeRepository;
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
        // Block if there's already an open cashbox with the same name (prevents duplicates, allows reopen after close)
        if (cashBoxRepository.existsByNameAndStatus(request.getName(), CashBoxStatus.ABIERTA)) {
            throw new BusinessLogicException("Ya hay una caja abierta con ese nombre. Debes cerrarla antes de abrir una nueva.");
        }

        Employee employee = null;
        if (request.getEmployeeId() != null) {
            if (cashBoxRepository.existsByEmployeeIdAndStatus(request.getEmployeeId(), CashBoxStatus.ABIERTA)) {
                throw new BusinessLogicException("Ya tienes una caja abierta. Debes cerrarla antes de abrir una nueva.");
            }
            employee = employeeRepository.findById(request.getEmployeeId())
                    .orElseThrow(() -> new ResourceNotFoundException("Empleado no encontrado"));
        }

        CashBox cashBox = cashBoxMapper.toEntity(request);
        cashBox.setEmployee(employee);
        cashBox.setStatus(CashBoxStatus.ABIERTA);
        cashBox.setOpeningTime(LocalDateTime.now());
        cashBox.setCurrentBalance(request.getOpeningAmount());
        cashBox.setCollectedSales(BigDecimal.ZERO);
        cashBox.setDigitalBalance(BigDecimal.ZERO); // siempre inicializa en 0 para cajas nuevas

        return cashBoxMapper.toResponse(cashBoxRepository.save(cashBox));
    }

    @Override
    @Transactional
    public CashBoxResponse closeCashBox(Integer id, CloseCashboxRequest request) {
        CashBox cashBox = cashBoxRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Caja no encontrada"));

        if (cashBox.getStatus() == CashBoxStatus.CERRADA) {
            throw new BusinessLogicException("La caja ya está cerrada");
        }

        cashBox.setStatus(CashBoxStatus.CERRADA);
        cashBox.setClosingTime(LocalDateTime.now());
        if (request != null && request.getClosingAmount() != null) {
            cashBox.setClosingAmount(request.getClosingAmount());
        }

        return cashBoxMapper.toResponse(cashBoxRepository.save(cashBox));
    }

    @Override
    @Transactional
    public MovementCashboxResponse addMovement(MovementCashboxRequest request) {
        CashBox cashBox = cashBoxRepository.findById(request.getCashBoxId())
                .orElseThrow(() -> new ResourceNotFoundException("Caja no encontrada"));

        if (cashBox.getStatus() == CashBoxStatus.CERRADA) {
            throw new BusinessLogicException("No se pueden agregar movimientos a una caja cerrada");
        }

        MovementCashbox movement = cashBoxMapper.toEntity(request);
        movement.setCashBox(cashBox);
        movement.setDate(LocalDate.now());
        movement.setTime(LocalTime.now());

        if (movement.getType() == MovementType.INGRESO) {
            cashBox.setCurrentBalance(cashBox.getCurrentBalance().add(movement.getAmount()));
        } else {
            cashBox.setCurrentBalance(cashBox.getCurrentBalance().subtract(movement.getAmount()));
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

    @Override
    @Transactional(readOnly = true)
    public CashBoxResponse getLatestCashBoxByEmployeeId(Long employeeId) {
        CashBox cashBox = cashBoxRepository.findFirstByEmployeeIdOrderByOpeningTimeDesc(employeeId)
                .orElseThrow(() -> new ResourceNotFoundException("No se encontró ninguna caja para este empleado"));
        return cashBoxMapper.toResponse(cashBox);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<CashBoxResponse> getCashBoxesByEmployeeIdPaginated(Long employeeId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("openingTime").descending());
        return cashBoxRepository.findByEmployeeId(employeeId, pageable)
                .map(cashBoxMapper::toResponse);
    }

    @Override
    @Transactional
    public void registerSalePayment(Integer cashBoxId, BigDecimal saleAmount, PaymentMethod paymentMethod,
                                    BigDecimal amountReceived, String orderCode, String cobradoPor) {
        CashBox cashBox = cashBoxRepository.findById(cashBoxId)
                .orElseThrow(() -> new ResourceNotFoundException("Caja no encontrada"));

        if (cashBox.getStatus() == CashBoxStatus.CERRADA) {
            throw new BusinessLogicException("La caja está cerrada. No se puede registrar la venta.");
        }

        boolean isEfectivo = paymentMethod == PaymentMethod.EFECTIVO;
        boolean hasVuelto = isEfectivo && amountReceived != null && amountReceived.compareTo(saleAmount) > 0;
        BigDecimal vuelto = hasVuelto ? amountReceived.subtract(saleAmount) : BigDecimal.ZERO;

        // INGRESO registra lo que físicamente entró en caja:
        //   · Efectivo con vuelto: amountReceived (ej. S/ 100)
        //   · Efectivo exacto o sin dato: saleAmount (ej. S/ 92)
        //   · Digital: saleAmount (va a digitalBalance, no currentBalance)
        BigDecimal ingresoAmount = (isEfectivo && amountReceived != null) ? amountReceived : saleAmount;

        MovementCashbox movement = new MovementCashbox();
        movement.setCashBox(cashBox);
        movement.setDate(LocalDate.now());
        movement.setTime(LocalTime.now());
        movement.setType(MovementType.INGRESO);
        movement.setAmount(ingresoAmount);
        movement.setPaymentMethod(paymentMethod.name());
        movement.setDescription("Venta cobrada por " + cobradoPor + " - Pedido " + orderCode);
        movement.setOrderCodes(orderCode);
        movementRepository.save(movement);

        if (isEfectivo) {
            // currentBalance += ingresoAmount - vuelto = += saleAmount  (red neto correcto)
            BigDecimal newBalance = cashBox.getCurrentBalance().add(ingresoAmount);

            if (hasVuelto) {
                MovementCashbox vueltoMovement = new MovementCashbox();
                vueltoMovement.setCashBox(cashBox);
                vueltoMovement.setDate(LocalDate.now());
                vueltoMovement.setTime(LocalTime.now());
                vueltoMovement.setType(MovementType.EGRESO);
                vueltoMovement.setAmount(vuelto);
                vueltoMovement.setDescription("Vuelto entregado por " + cobradoPor + " - Pedido " + orderCode);
                vueltoMovement.setOrderCodes(orderCode);
                movementRepository.save(vueltoMovement);

                newBalance = newBalance.subtract(vuelto);
            }
            cashBox.setCurrentBalance(newBalance);
        } else {
            BigDecimal currentDigital = cashBox.getDigitalBalance() != null
                    ? cashBox.getDigitalBalance()
                    : BigDecimal.ZERO;
            cashBox.setDigitalBalance(currentDigital.add(saleAmount));
        }

        cashBox.setCollectedSales(cashBox.getCollectedSales().add(saleAmount));
        cashBoxRepository.save(cashBox);
    }

    @Override
    @Transactional(readOnly = true)
    public Integer findActiveCashBoxId() {
        return cashBoxRepository.findFirstByStatusOrderByOpeningTimeDesc(CashBoxStatus.ABIERTA)
                .map(CashBox::getId)
                .orElseThrow(() -> new BusinessLogicException("No hay ninguna caja abierta. Abre una caja antes de registrar ventas."));
    }
}
