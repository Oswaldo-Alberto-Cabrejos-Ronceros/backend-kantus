package com.kantus.kantusbackend.cashbox.service;

import com.kantus.kantusbackend.cashbox.dto.CashBoxRequest;
import com.kantus.kantusbackend.cashbox.dto.CashBoxResponse;
import com.kantus.kantusbackend.cashbox.dto.CloseCashboxRequest;
import com.kantus.kantusbackend.cashbox.dto.MovementCashboxRequest;
import com.kantus.kantusbackend.cashbox.dto.MovementCashboxResponse;
import com.kantus.kantusbackend.cashbox.enums.CashBoxStatus;
import com.kantus.kantusbackend.sale.enums.PaymentMethod;
import org.springframework.data.domain.Page;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public interface ICashBoxService {
    CashBoxResponse getCashBoxById(Integer id);
    Page<CashBoxResponse> searchCashBoxes(String name, CashBoxStatus status, LocalDateTime startDate, LocalDateTime endDate, int page, int size);
    CashBoxResponse openCashBox(CashBoxRequest request);
    CashBoxResponse closeCashBox(Integer id, CloseCashboxRequest request);
    CashBoxResponse getLatestCashBoxByEmployeeId(Long employeeId);
    Page<CashBoxResponse> getCashBoxesByEmployeeIdPaginated(Long employeeId, int page, int size);
    
    MovementCashboxResponse addMovement(MovementCashboxRequest request);
    List<MovementCashboxResponse> getMovementsByCashBoxId(Integer cashBoxId);
    Page<MovementCashboxResponse> getMovementsByCashBoxIdPaginated(Integer cashBoxId, int page, int size);

    void registerSalePayment(Integer cashBoxId, BigDecimal saleAmount, PaymentMethod paymentMethod,
                             BigDecimal amountReceived, String orderCode, String cobradoPor);

    /** Devuelve la ID de la primera caja con estado ABIERTA (más reciente). Útil para delivery. */
    Integer findActiveCashBoxId();
}
