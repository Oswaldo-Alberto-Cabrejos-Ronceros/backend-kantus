package com.kantus.kantusbackend.order.controller;

// Future: /api/v1/orders
import com.kantus.kantusbackend.order.dto.OrderDeliveryDto;
import com.kantus.kantusbackend.order.dto.OrderRequest;
import com.kantus.kantusbackend.order.dto.OrderResponse;
import com.kantus.kantusbackend.order.enums.OrderStatus;
import com.kantus.kantusbackend.order.enums.OrderType;
import com.kantus.kantusbackend.order.service.IOrderService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final IOrderService orderService;

    @Autowired
    public OrderController(IOrderService orderService) {
        this.orderService = orderService;
    }

    @GetMapping
    public Page<OrderResponse> getOrders(
            @RequestParam(required = false) OrderType type,
            @RequestParam(required = false) OrderStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return orderService.getOrders(type, status, page, size);
    }

    @GetMapping("/{id}")
    public OrderResponse getOrderById(@PathVariable Integer id) {
        return orderService.getOrderById(id);
    }

    // Seguimiento del cliente por código (público — sin login)
    @GetMapping("/by-code/{code}")
    public OrderResponse getOrderByCode(@PathVariable String code) {
        return orderService.getOrderByCode(code);
    }

    // Pedidos abiertos de una mesa (cuenta de mesa) — mozo/cajero
    @GetMapping("/by-table/{tableId}")
    public java.util.List<OrderResponse> getActiveOrdersByTable(@PathVariable Integer tableId) {
        return orderService.getActiveOrdersByTable(tableId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OrderResponse createOrder(@Valid @RequestBody OrderRequest request) {
        return orderService.createOrder(request);
    }

    @PatchMapping("/{id}/status")
    public OrderResponse updateOrderStatus(@PathVariable Integer id, @RequestParam OrderStatus status) {
        return orderService.updateOrderStatus(id, status);
    }

    // Anular una comanda — solo si está PENDIENTE (mozo/cajero/admin)
    @PatchMapping("/{id}/cancel")
    public OrderResponse cancelOrder(@PathVariable Integer id) {
        return orderService.cancelOrder(id);
    }

    @GetMapping("/delivery")
    public Page<OrderDeliveryDto> getDeliveryOrders(
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return orderService.getDeliveryOrders(status, page, size);
    }
}
