package com.kantus.kantusbackend.sale.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.kantus.kantusbackend.cashbox.entity.CashBox;
import com.kantus.kantusbackend.cashbox.entity.MovementCashbox;
import com.kantus.kantusbackend.cashbox.enums.CashBoxStatus;
import com.kantus.kantusbackend.cashbox.enums.MovementType;
import com.kantus.kantusbackend.cashbox.repository.CashBoxRepository;
import com.kantus.kantusbackend.cashbox.repository.MovementCashboxRepository;
import com.kantus.kantusbackend.comprobante.dto.ComprobanteRequest;
import com.kantus.kantusbackend.comprobante.entity.Comprobante;
import com.kantus.kantusbackend.comprobante.service.IComprobanteService;
import com.kantus.kantusbackend.config.exception.BusinessLogicException;
import com.kantus.kantusbackend.config.exception.ResourceNotFoundException;
import com.kantus.kantusbackend.order.entity.Order;
import com.kantus.kantusbackend.order.entity.OrderItem;
import com.kantus.kantusbackend.order.enums.OrderStatus;
import com.kantus.kantusbackend.order.repository.OrderRepository;
import com.kantus.kantusbackend.sale.dto.SaleRequest;
import com.kantus.kantusbackend.sale.dto.SaleResponse;
import com.kantus.kantusbackend.sale.dto.SaleSummaryDto;
import com.kantus.kantusbackend.sale.entity.Sale;
import com.kantus.kantusbackend.sale.enums.PaymentMethod;
import com.kantus.kantusbackend.sale.mapper.SaleMapper;
import com.kantus.kantusbackend.sale.repository.SaleRepository;
import com.kantus.kantusbackend.security.session.entity.CustomUserDetails;
import com.kantus.kantusbackend.user.entity.User;
import com.kantus.kantusbackend.user.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class SaleServiceImpl implements ISaleService {

    private final SaleRepository saleRepository;
    private final OrderRepository orderRepository;
    private final SaleMapper saleMapper;
    private final CashBoxRepository cashBoxRepository;
    private final MovementCashboxRepository movementCashboxRepository;
    private final UserRepository userRepository;
    private final IComprobanteService comprobanteService;
    // Instancia local — evita dependencia del bean Jackson autoconfigured
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Autowired
    public SaleServiceImpl(SaleRepository saleRepository,
                           OrderRepository orderRepository,
                           SaleMapper saleMapper,
                           CashBoxRepository cashBoxRepository,
                           MovementCashboxRepository movementCashboxRepository,
                           UserRepository userRepository,
                           IComprobanteService comprobanteService) {
        this.saleRepository = saleRepository;
        this.orderRepository = orderRepository;
        this.saleMapper = saleMapper;
        this.cashBoxRepository = cashBoxRepository;
        this.movementCashboxRepository = movementCashboxRepository;
        this.userRepository = userRepository;
        this.comprobanteService = comprobanteService;
    }

    /** Obtiene el nombre completo del usuario autenticado directamente desde el JWT (no falsificable desde el frontend). */
    private String getAuthenticatedUserName() {
        try {
            CustomUserDetails userDetails = (CustomUserDetails) SecurityContextHolder
                    .getContext().getAuthentication().getPrincipal();
            return userRepository.findById(userDetails.getId())
                    .map(u -> u.getPerson().getName() + " " + u.getPerson().getLastname())
                    .orElse(userDetails.getUsername()); // fallback al email si no hay Person
        } catch (Exception e) {
            return "Desconocido";
        }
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
    public Page<SaleResponse> searchSales(PaymentMethod metodo, LocalDateTime startDate, LocalDateTime endDate, String codigo, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("fecha").descending());
        return saleRepository.findSalesWithFilters(metodo, startDate, endDate, codigo, pageable)
                .map(saleMapper::toResponse);
    }

    @Override
    @Transactional
    public SaleResponse createSale(SaleRequest request) {
        Order order = orderRepository.findById(request.getOrderId())
                .orElseThrow(() -> new ResourceNotFoundException("Pedido no encontrado"));

        if (order.getStatus() == OrderStatus.CANCELADO) {
            throw new BusinessLogicException("No se puede cobrar un pedido cancelado");
        }

        if (order.getStatus() == OrderStatus.ENTREGADO) {
            throw new BusinessLogicException("Este pedido ya fue cobrado");
        }

        // Verificar que la caja esté abierta
        CashBox cashBox = cashBoxRepository.findById(request.getCashBoxId())
                .orElseThrow(() -> new ResourceNotFoundException("Caja no encontrada"));

        if (cashBox.getStatus() == CashBoxStatus.CERRADA) {
            throw new BusinessLogicException("La caja está cerrada. No se puede registrar la venta.");
        }

        // Nombre del empleado autenticado (mozo o cajero que está cobrando)
        String cobradoPor = getAuthenticatedUserName();

        // Crear la venta
        Sale sale = new Sale();
        sale.setOrder(order);
        sale.setCodigo("SAL-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        sale.setFecha(LocalDateTime.now());
        sale.setMetodo(request.getMetodo());
        sale.setMonto(order.getTotalPrice());
        Sale savedSale = saleRepository.save(sale);

        // Registrar movimiento de ingreso en la caja — incluye quién cobró
        MovementCashbox movement = new MovementCashbox();
        movement.setCashBox(cashBox);
        movement.setDia(LocalDate.now());
        movement.setHora(LocalTime.now());
        movement.setTipo(MovementType.INGRESO);
        movement.setMonto(order.getTotalPrice());
        movement.setMetodoPago(request.getMetodo().name());
        movement.setDescripcion("Venta cobrada por " + cobradoPor + " - Pedido " + order.getCode());
        movement.setCodigoPedidos(order.getCode());
        movementCashboxRepository.save(movement);

        // Actualizar saldo según método de pago:
        // - EFECTIVO: entra a la caja física (currentBalance)
        // - Digital (YAPE, TARJETA, MERCADO_PAGO): va a cuenta bancaria/digital (digitalBalance)
        boolean isEfectivo = request.getMetodo() == PaymentMethod.EFECTIVO;

        if (isEfectivo) {
            java.math.BigDecimal newBalance = cashBox.getCurrentBalance().add(order.getTotalPrice());

            // Registrar vuelto como EGRESO si el cliente pagó de más en efectivo
            if (request.getAmountReceived() != null
                    && request.getAmountReceived().compareTo(order.getTotalPrice()) > 0) {

                java.math.BigDecimal vuelto = request.getAmountReceived().subtract(order.getTotalPrice());

                MovementCashbox vueltoMovement = new MovementCashbox();
                vueltoMovement.setCashBox(cashBox);
                vueltoMovement.setDia(LocalDate.now());
                vueltoMovement.setHora(LocalTime.now());
                vueltoMovement.setTipo(MovementType.EGRESO);
                vueltoMovement.setMonto(vuelto);
                vueltoMovement.setDescripcion("Vuelto entregado por " + cobradoPor + " - Pedido " + order.getCode() + " (declaró recibir S/ " + request.getAmountReceived() + ")");
                vueltoMovement.setCodigoPedidos(order.getCode());
                movementCashboxRepository.save(vueltoMovement);

                newBalance = newBalance.subtract(vuelto);
            }
            cashBox.setCurrentBalance(newBalance);
        } else {
            // Pago digital: acumula en digitalBalance, NO toca el efectivo de caja
            // getDigitalBalance() puede ser null en cajas creadas antes de esta columna
            java.math.BigDecimal currentDigital = cashBox.getDigitalBalance() != null
                    ? cashBox.getDigitalBalance()
                    : java.math.BigDecimal.ZERO;
            cashBox.setDigitalBalance(currentDigital.add(order.getTotalPrice()));
        }

        // collectedSales suma todos los métodos (métrica de ingresos totales del turno)
        cashBox.setCollectedSales(cashBox.getCollectedSales().add(order.getTotalPrice()));
        cashBoxRepository.save(cashBox);

        // Marcar pedido como entregado
        order.setStatus(OrderStatus.ENTREGADO);
        orderRepository.save(order);

        // Crear comprobante si el cliente lo solicitó
        SaleResponse response = saleMapper.toResponse(savedSale);
        if (request.getComprobante() != null) {
            try {
                ComprobanteRequest cr = request.getComprobante();
                Comprobante comprobante = new Comprobante();
                comprobante.setTipo(cr.getTipo());
                comprobante.setClienteNombre(cr.getClienteNombre());
                comprobante.setClienteDocumento(cr.getClienteDocumento());
                comprobante.setOrderCode(order.getCode());
                comprobante.setSaleCode(savedSale.getCodigo());
                comprobante.setTotal(order.getTotalPrice());
                comprobante.setMetodoPago(request.getMetodo().name());
                comprobante.setCobradoPor(cobradoPor);
                comprobante.setFechaEmision(LocalDateTime.now());

                // Construir JSON de ítems desde los OrderItems
                List<Map<String, Object>> items = new ArrayList<>();
                for (OrderItem item : order.getItems()) {
                    Map<String, Object> itemMap = new HashMap<>();
                    itemMap.put("nombre", item.getProduct().getName());
                    itemMap.put("cantidad", item.getQuantity());
                    itemMap.put("precioUnit", item.getPriceUnitary());
                    itemMap.put("subtotal", item.getPriceUnitary().multiply(java.math.BigDecimal.valueOf(item.getQuantity())));
                    items.add(itemMap);
                }
                comprobante.setItemsJson(objectMapper.writeValueAsString(items));
                Comprobante saved = comprobanteService.save(comprobante);
                response.setComprobanteId(saved.getId());
            } catch (Exception e) {
                // El comprobante no es crítico; loguear y continuar sin bloquear la venta
                System.err.println("Error al generar comprobante: " + e.getMessage());
            }
        }

        return response;
    }

    @Override
    @Transactional(readOnly = true)
    public java.util.List<SaleSummaryDto> getLatestSales(Integer limit) {
        Pageable pageable = PageRequest.of(0, limit);
        Page<Sale> sales = saleRepository.findAllByOrderByFechaDesc(pageable);
        return sales.stream().map(sale -> {
            SaleSummaryDto dto = new SaleSummaryDto();
            dto.setId(sale.getId());
            dto.setCliente(sale.getOrder().getCustomerName() != null ? sale.getOrder().getCustomerName() : "Público General");
            dto.setFecha(sale.getFecha());
            dto.setTotal(sale.getMonto());
            dto.setEstado(sale.getOrder().getStatus().name());
            dto.setMetodoPago(sale.getMetodo().name());
            dto.setOrderId(sale.getOrder().getId());
            return dto;
        }).toList();
    }
}
