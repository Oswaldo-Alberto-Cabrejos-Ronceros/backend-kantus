package com.kantus.kantusbackend.sale.service;

import com.kantus.kantusbackend.config.exception.ResourceNotFoundException;
import com.kantus.kantusbackend.order.entity.Order;
import com.kantus.kantusbackend.order.enums.OrderStatus;
import com.kantus.kantusbackend.order.repository.OrderRepository;
import com.kantus.kantusbackend.sale.dto.SaleRequest;
import com.kantus.kantusbackend.sale.dto.SaleResponse;
import com.kantus.kantusbackend.sale.entity.Sale;
import com.kantus.kantusbackend.sale.enums.PaymentMethod;
import com.kantus.kantusbackend.sale.mapper.SaleMapper;
import com.kantus.kantusbackend.sale.repository.SaleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class SaleServiceImpl implements ISaleService {

    private final SaleRepository saleRepository;
    private final OrderRepository orderRepository;
    private final SaleMapper saleMapper;

    @Autowired
    public SaleServiceImpl(SaleRepository saleRepository,
                           OrderRepository orderRepository,
                           SaleMapper saleMapper) {
        this.saleRepository = saleRepository;
        this.orderRepository = orderRepository;
        this.saleMapper = saleMapper;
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
    public Page<SaleResponse> searchSales(PaymentMethod metodo, LocalDateTime startDate, LocalDateTime endDate, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("fecha").descending());
        return saleRepository.findSalesWithFilters(metodo, startDate, endDate, pageable)
                .map(saleMapper::toResponse);
    }

    @Override
    @Transactional
    public SaleResponse createSale(SaleRequest request) {
        Order order = orderRepository.findById(request.getOrderId())
                .orElseThrow(() -> new ResourceNotFoundException("Pedido no encontrado"));

        if (order.getStatus() == OrderStatus.CANCELADO) {
            throw new IllegalStateException("No se puede cobrar un pedido cancelado");
        }

        Sale sale = new Sale();
        sale.setOrder(order);
        sale.setCodigo("SAL-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        sale.setFecha(LocalDateTime.now());
        sale.setMetodo(request.getMetodo());
        sale.setMonto(order.getTotalPrice());

        // Update order status if needed
        order.setStatus(OrderStatus.ENTREGADO);
        orderRepository.save(order);

        return saleMapper.toResponse(saleRepository.save(sale));
    }

    @Override
    @Transactional(readOnly = true)
    public java.util.List<com.kantus.kantusbackend.sale.dto.SaleSummaryDto> getLatestSales(Integer limit) {
        Pageable pageable = PageRequest.of(0, limit);
        Page<Sale> sales = saleRepository.findAllByOrderByFechaDesc(pageable);
        return sales.stream().map(sale -> {
            com.kantus.kantusbackend.sale.dto.SaleSummaryDto dto = new com.kantus.kantusbackend.sale.dto.SaleSummaryDto();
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
