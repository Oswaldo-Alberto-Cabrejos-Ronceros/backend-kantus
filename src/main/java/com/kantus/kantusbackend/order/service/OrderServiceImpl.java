package com.kantus.kantusbackend.order.service;

import com.kantus.kantusbackend.config.exception.ResourceNotFoundException;
import com.kantus.kantusbackend.order.dto.OrderItemRequest;
import com.kantus.kantusbackend.order.dto.OrderRequest;
import com.kantus.kantusbackend.order.dto.OrderResponse;
import com.kantus.kantusbackend.order.entity.Order;
import com.kantus.kantusbackend.order.entity.OrderItem;
import com.kantus.kantusbackend.order.enums.OrderStatus;
import com.kantus.kantusbackend.order.enums.OrderType;
import com.kantus.kantusbackend.order.mapper.OrderMapper;
import com.kantus.kantusbackend.order.repository.OrderRepository;
import com.kantus.kantusbackend.product.entity.Product;
import com.kantus.kantusbackend.product.repository.ProductRepository;
import com.kantus.kantusbackend.table.entity.RestaurantTable;
import com.kantus.kantusbackend.table.repository.RestaurantTableRepository;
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
    private final ProductRepository productRepository;
    private final RestaurantTableRepository tableRepository;

    @Autowired
    public OrderServiceImpl(OrderRepository orderRepository, OrderMapper orderMapper,
                            ProductRepository productRepository, RestaurantTableRepository tableRepository) {
        this.orderRepository = orderRepository;
        this.orderMapper = orderMapper;
        this.productRepository = productRepository;
        this.tableRepository = tableRepository;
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
            RestaurantTable table = tableRepository.findById(request.getTableId())
                    .orElseThrow(() -> new ResourceNotFoundException("Mesa no encontrada"));
            order.setTable(table);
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
            Product product = productRepository.findById(itemRequest.getProductId())
                    .orElseThrow(() -> new ResourceNotFoundException("Producto no encontrado con ID: " + itemRequest.getProductId()));
            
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
}
