package com.kantus.kantusbackend.sale.service;

import com.kantus.kantusbackend.cashbox.service.ICashBoxService;
import com.kantus.kantusbackend.comprobante.dto.ComprobanteRequest;
import com.kantus.kantusbackend.comprobante.dto.SaleItemDto;
import com.kantus.kantusbackend.comprobante.enums.ComprobanteType;
import com.kantus.kantusbackend.comprobante.service.IComprobanteService;
import com.kantus.kantusbackend.config.exception.BusinessLogicException;
import com.kantus.kantusbackend.config.exception.ResourceNotFoundException;
import com.kantus.kantusbackend.order.entity.Order;
import com.kantus.kantusbackend.order.enums.OrderStatus;
import com.kantus.kantusbackend.order.service.IOrderService;
import com.kantus.kantusbackend.sale.dto.SaleRequest;
import com.kantus.kantusbackend.sale.dto.SaleResponse;
import com.kantus.kantusbackend.sale.dto.SaleSummaryDto;
import com.kantus.kantusbackend.sale.entity.Sale;
import com.kantus.kantusbackend.sale.enums.PaymentMethod;
import com.kantus.kantusbackend.sale.mapper.SaleMapper;
import com.kantus.kantusbackend.sale.repository.SaleRepository;
import com.kantus.kantusbackend.user.service.IUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class SaleServiceImpl implements ISaleService {

    private final SaleRepository saleRepository;
    private final IOrderService orderService;
    private final SaleMapper saleMapper;
    private final ICashBoxService cashBoxService;
    private final IUserService userService;
    private final IComprobanteService comprobanteService;

    @Autowired
    public SaleServiceImpl(SaleRepository saleRepository,
                           IOrderService orderService,
                           SaleMapper saleMapper,
                           ICashBoxService cashBoxService,
                           IUserService userService,
                           IComprobanteService comprobanteService) {
        this.saleRepository = saleRepository;
        this.orderService = orderService;
        this.saleMapper = saleMapper;
        this.cashBoxService = cashBoxService;
        this.userService = userService;
        this.comprobanteService = comprobanteService;
    }

    @Override
    @Transactional(readOnly = true)
    public SaleResponse getSaleById(Integer id) {
        Sale sale = saleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Venta no encontrada"));
        return saleMapper.toResponse(sale);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<SaleResponse> searchSales(PaymentMethod paymentMethod, LocalDateTime startDate, LocalDateTime endDate, String code, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("date").descending());
        return saleRepository.findSalesWithFilters(paymentMethod, startDate, endDate, code, pageable)
                .map(saleMapper::toResponse);
    }

    @Override
    @Transactional
    public SaleResponse createSale(SaleRequest request) {
        Order order = orderService.getOrderEntityById(request.getOrderId());

        if (order.getStatus() == OrderStatus.CANCELADO) {
            throw new BusinessLogicException("No se puede cobrar un pedido cancelado");
        }

        if (order.getStatus() == OrderStatus.ENTREGADO) {
            throw new BusinessLogicException("Este pedido ya fue cobrado");
        }

        String cobradoPor = userService.getAuthenticatedUserFullName();

        Sale sale = new Sale();
        sale.setOrder(order);
        sale.setCode("SAL-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        sale.setDate(LocalDateTime.now());
        sale.setPaymentMethod(request.getPaymentMethod());
        sale.setAmount(order.getTotalPrice());
        Sale savedSale = saleRepository.save(sale);

        // Si no se proporcionó cashBoxId, busca la caja activa automáticamente (útil para delivery)
        Integer cashBoxId = request.getCashBoxId() != null
                ? request.getCashBoxId()
                : cashBoxService.findActiveCashBoxId();

        cashBoxService.registerSalePayment(cashBoxId, order.getTotalPrice(),
                request.getPaymentMethod(), request.getAmountReceived(), order.getCode(), cobradoPor);

        orderService.updateOrderStatus(order.getId(), OrderStatus.ENTREGADO);

        // ── Siempre se genera una BOLETA automáticamente ──────────────────────────
        // Los datos del cliente son opcionales; si están vacíos se usan valores por defecto.
        ComprobanteRequest cr = request.getComprobante() != null
                ? request.getComprobante()
                : new ComprobanteRequest();

        if (cr.getTipo() == null) {
            cr.setTipo(ComprobanteType.BOLETA);
        }
        if (cr.getClienteNombre() == null || cr.getClienteNombre().isBlank()) {
            cr.setClienteNombre("Público General");
        }
        if (cr.getClienteDocumento() == null || cr.getClienteDocumento().isBlank()) {
            cr.setClienteDocumento("00000000");
        }

        List<SaleItemDto> saleItems = order.getItems().stream()
                .map(item -> new SaleItemDto(item.getProduct().getName(),
                        item.getQuantity(), item.getPriceUnitary()))
                .toList();

        SaleResponse response = saleMapper.toResponse(savedSale);
        comprobanteService.createForSale(cr, order.getCode(), savedSale.getCode(),
                        order.getTotalPrice(), request.getPaymentMethod().name(), cobradoPor, saleItems)
                .ifPresent(response::setComprobanteId);

        return response;
    }

    @Override
    @Transactional(readOnly = true)
    public List<SaleSummaryDto> getLatestSales(Integer limit) {
        Pageable pageable = PageRequest.of(0, limit);
        Page<Sale> sales = saleRepository.findAllByOrderByDateDesc(pageable);
        return sales.stream().map(sale -> {
            SaleSummaryDto dto = new SaleSummaryDto();
            dto.setId(sale.getId());
            dto.setCustomerName(sale.getOrder().getCustomerName() != null ? sale.getOrder().getCustomerName() : "Público General");
            dto.setDate(sale.getDate());
            dto.setTotal(sale.getAmount());
            dto.setStatus(sale.getOrder().getStatus().name());
            dto.setPaymentMethod(sale.getPaymentMethod().name());
            dto.setOrderId(sale.getOrder().getId());
            return dto;
        }).toList();
    }
}
