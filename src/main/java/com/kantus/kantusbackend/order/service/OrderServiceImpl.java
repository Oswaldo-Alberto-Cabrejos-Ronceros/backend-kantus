package com.kantus.kantusbackend.order.service;

import com.kantus.kantusbackend.config.exception.ResourceNotFoundException;
import com.kantus.kantusbackend.order.dto.OrderDeliveryDto;
import com.kantus.kantusbackend.order.dto.OrderRequest;
import com.kantus.kantusbackend.order.dto.OrderResponse;
import com.kantus.kantusbackend.order.entity.Order;
import com.kantus.kantusbackend.order.entity.OrderItem;
import com.kantus.kantusbackend.order.enums.OrderStatus;
import com.kantus.kantusbackend.order.enums.OrderType;
import com.kantus.kantusbackend.order.dto.OrderItemRequest;
import com.kantus.kantusbackend.order.mapper.OrderMapper;
import com.kantus.kantusbackend.order.repository.OrderRepository;
import com.kantus.kantusbackend.product.entity.Product;
import com.kantus.kantusbackend.product.service.IProductService;
import com.kantus.kantusbackend.table.entity.RestaurantTable;
import com.kantus.kantusbackend.table.service.IRestaurantTableService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class OrderServiceImpl implements IOrderService {

    private final OrderRepository orderRepository;
    private final OrderMapper orderMapper;
    private final IProductService productService;
    private final IRestaurantTableService tableService;

    @Autowired
    public OrderServiceImpl(OrderRepository orderRepository, OrderMapper orderMapper,
                            IProductService productService, IRestaurantTableService tableService) {
        this.orderRepository = orderRepository;
        this.orderMapper = orderMapper;
        this.productService = productService;
        this.tableService = tableService;
    }

    @Override
    @Transactional(readOnly = true)
    public OrderResponse getOrderById(Integer id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Pedido no encontrado"));
        return orderMapper.toResponse(order);
    }

    @Override
    @Transactional(readOnly = true)
    public Order getOrderEntityById(Integer id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Pedido no encontrado"));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<OrderResponse> getOrders(OrderType type, OrderStatus status, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        
        Page<Order> orders;
        if (type != null && status != null) {
            orders = orderRepository.findByTypeAndStatus(type, status, pageable);
        } else if (type != null) {
            orders = orderRepository.findByType(type, pageable);
        } else {
            orders = orderRepository.findAll(pageable);
        }
        
        return orders.map(orderMapper::toResponse);
    }

    @Override
    @Transactional
    public OrderResponse createOrder(OrderRequest request) {
        Order order = new Order();
        order.setCode("ORD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        order.setStatus(OrderStatus.PENDIENTE);
        
        OrderType type = OrderType.valueOf(request.getType());
        order.setType(type);
        
        if (type == OrderType.SALON) {
            RestaurantTable table = tableService.getTableEntityById(request.getTableId());
            order.setTable(table);
            order.setPaymentMethod(request.getPaymentMethod());
        } else {
            order.setCustomerName(request.getCustomerName());
            order.setCustomerPhone(request.getCustomerPhone());
            order.setCustomerEmail(request.getCustomerEmail());
            order.setCustomerDni(request.getCustomerDni());
            order.setLocation(request.getLocation());
            order.setPaymentMethod(request.getPaymentMethod());
        }

        BigDecimal totalPrice = BigDecimal.ZERO;
        List<OrderItem> items = new ArrayList<>();

        for (OrderItemRequest itemRequest : request.getItems()) {
            Product product = productService.getProductEntityById(itemRequest.getProductId());
            
            OrderItem item = new OrderItem();
            item.setOrder(order);
            item.setProduct(product);
            item.setPriceUnitary(product.getPrice());
            item.setQuantity(itemRequest.getQuantity());
            
            items.add(item);
            
            totalPrice = totalPrice.add(product.getPrice().multiply(new BigDecimal(itemRequest.getQuantity())));
        }

        order.setItems(items);
        order.setTotalPrice(totalPrice);

        return orderMapper.toResponse(orderRepository.save(order));
    }

    @Override
    @Transactional
    public OrderResponse updateOrderStatus(Integer id, OrderStatus status) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Pedido no encontrado"));
        order.setStatus(status);
        return orderMapper.toResponse(orderRepository.save(order));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<OrderDeliveryDto> getDeliveryOrders(String statusStr, int page, int size) {
        OrderStatus status = statusStr != null && !statusStr.isEmpty() ? OrderStatus.valueOf(statusStr.toUpperCase()) : null;
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());

        Page<Order> orders;
        if (status != null) {
            orders = orderRepository.findByTypeAndStatus(OrderType.DELIVERY, status, pageable);
        } else {
            orders = orderRepository.findByType(OrderType.DELIVERY, pageable);
        }

        return orders.map(orderMapper::toDeliveryDto);
    }
}
