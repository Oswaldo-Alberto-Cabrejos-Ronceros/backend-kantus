package com.kantus.kantusbackend.sale.service;

import com.kantus.kantusbackend.cashbox.service.ICashBoxService;
import com.kantus.kantusbackend.comprobante.dto.ComprobanteRequest;
import com.kantus.kantusbackend.comprobante.dto.SaleItemDto;
import com.kantus.kantusbackend.comprobante.enums.ComprobanteType;
import com.kantus.kantusbackend.comprobante.service.IComprobanteService;
import com.kantus.kantusbackend.config.exception.BusinessLogicException;
import com.kantus.kantusbackend.config.exception.ResourceNotFoundException;
import com.kantus.kantusbackend.inventoryMovement.entity.MovementInventory;
import com.kantus.kantusbackend.inventoryMovement.enums.MovementTypeInventory;
import com.kantus.kantusbackend.inventoryMovement.repository.MovementInventoryRepository;
import com.kantus.kantusbackend.inventoryMovement.service.MovementInventoryServiceImpl;
import com.kantus.kantusbackend.order.entity.Order;
import com.kantus.kantusbackend.order.entity.OrderItem;
import com.kantus.kantusbackend.order.enums.OrderStatus;
import com.kantus.kantusbackend.order.service.IOrderService;
import com.kantus.kantusbackend.productInventory.entity.ProductInventory;
import com.kantus.kantusbackend.productInventory.repository.ProductInventoryRepository;
import com.kantus.kantusbackend.recipe.entity.RecipeItem;
import com.kantus.kantusbackend.recipe.service.IRecipeService;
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

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class SaleServiceImpl implements ISaleService {

    private final SaleRepository saleRepository;
    private final IOrderService orderService;
    private final SaleMapper saleMapper;
    private final ICashBoxService cashBoxService;
    private final IUserService userService;
    private final IComprobanteService comprobanteService;
    private final IRecipeService recipeService;
    private final ProductInventoryRepository productInventoryRepository;
    private final MovementInventoryRepository movementInventoryRepository;
    private final MovementInventoryServiceImpl movementInventoryService;

    @Autowired
    public SaleServiceImpl(SaleRepository saleRepository,
                           IOrderService orderService,
                           SaleMapper saleMapper,
                           ICashBoxService cashBoxService,
                           IUserService userService,
                           IComprobanteService comprobanteService,
                           IRecipeService recipeService,
                           ProductInventoryRepository productInventoryRepository,
                           MovementInventoryRepository movementInventoryRepository,
                           MovementInventoryServiceImpl movementInventoryService) {
        this.saleRepository = saleRepository;
        this.orderService = orderService;
        this.saleMapper = saleMapper;
        this.cashBoxService = cashBoxService;
        this.userService = userService;
        this.comprobanteService = comprobanteService;
        this.recipeService = recipeService;
        this.productInventoryRepository = productInventoryRepository;
        this.movementInventoryRepository = movementInventoryRepository;
        this.movementInventoryService = movementInventoryService;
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
        // Cuenta de mesa: si llegan varias comandas (orderIds) se cobran juntas en
        // una sola venta, un solo movimiento de caja y una sola boleta.
        List<Order> orders = resolveOrdersToCharge(request);

        for (Order order : orders) {
            if (order.getStatus() == OrderStatus.CANCELADO) {
                throw new BusinessLogicException("No se puede cobrar el pedido " + order.getCode() + ": está cancelado");
            }
            if (order.getStatus() == OrderStatus.ENTREGADO) {
                throw new BusinessLogicException("El pedido " + order.getCode() + " ya fue cobrado");
            }
        }

        if (orders.size() > 1) {
            long distinctTables = orders.stream()
                    .map(o -> o.getTable() != null ? o.getTable().getId() : null)
                    .distinct()
                    .count();
            if (distinctTables > 1) {
                throw new BusinessLogicException("Todas las comandas de la cuenta deben ser de la misma mesa");
            }
        }

        Order principalOrder = orders.get(0);
        BigDecimal totalAmount = orders.stream()
                .map(Order::getTotalPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        String combinedOrderCode = orders.stream()
                .map(Order::getCode)
                .collect(Collectors.joining(" + "));

        String cobradoPor = userService.getAuthenticatedUserFullName();

        Sale sale = new Sale();
        sale.setOrder(principalOrder);
        sale.setCode("SAL-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        sale.setDate(LocalDateTime.now());
        sale.setPaymentMethod(request.getPaymentMethod());
        sale.setAmount(totalAmount);
        Sale savedSale = saleRepository.save(sale);

        // Si no se proporcionó cashBoxId, busca la caja activa automáticamente (útil para delivery)
        Integer cashBoxId = request.getCashBoxId() != null
                ? request.getCashBoxId()
                : cashBoxService.findActiveCashBoxId();

        cashBoxService.registerSalePayment(cashBoxId, totalAmount,
                request.getPaymentMethod(), request.getAmountReceived(), combinedOrderCode, cobradoPor);

        for (Order order : orders) {
            orderService.updateOrderStatus(order.getId(), OrderStatus.ENTREGADO);
        }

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

        // La boleta incluye los ítems de todas las comandas cobradas
        List<SaleItemDto> saleItems = orders.stream()
                .flatMap(order -> order.getItems().stream())
                .map(item -> new SaleItemDto(item.getProduct().getName(),
                        item.getQuantity(), item.getPriceUnitary()))
                .toList();

        SaleResponse response = saleMapper.toResponse(savedSale);
        comprobanteService.createForSale(cr, combinedOrderCode, savedSale.getCode(),
                        totalAmount, request.getPaymentMethod().name(), cobradoPor, saleItems,
                        request.getAmountReceived())
                .ifPresent(response::setComprobanteId);

        // ── Descuento automático de inventario por receta ─────────────────────
        for (Order order : orders) {
            deductInventoryForSale(order, savedSale.getId());
        }

        return response;
    }

    /**
     * Devuelve los pedidos a cobrar: la lista de {@code orderIds} (cuenta de mesa)
     * si está presente, o el {@code orderId} único como caso normal.
     */
    private List<Order> resolveOrdersToCharge(SaleRequest request) {
        List<Integer> ids;
        if (request.getOrderIds() != null && !request.getOrderIds().isEmpty()) {
            ids = request.getOrderIds().stream().distinct().toList();
        } else if (request.getOrderId() != null) {
            ids = List.of(request.getOrderId());
        } else {
            throw new BusinessLogicException("Debe indicar el pedido a cobrar (orderId u orderIds)");
        }
        return ids.stream().map(orderService::getOrderEntityById).toList();
    }

    /**
     * Por cada ítem del pedido busca la receta del producto y descuenta
     * la cantidad correspondiente del inventario, registrando un movimiento
     * SALIDA_VENTA por cada ingrediente afectado.
     * Si un producto no tiene receta configurada se omite sin error.
     */
    private void deductInventoryForSale(Order order, Integer saleId) {
        for (OrderItem orderItem : order.getItems()) {
            Integer productId = orderItem.getProduct().getId();
            List<RecipeItem> recipeItems = recipeService.getRecipeEntitiesByProductId(productId);

            for (RecipeItem recipeItem : recipeItems) {
                BigDecimal totalQty = recipeItem.getQuantity()
                        .multiply(BigDecimal.valueOf(orderItem.getQuantity()));

                ProductInventory ingredient = productInventoryRepository
                        .findById(recipeItem.getIngredient().getId())
                        .orElse(null);
                if (ingredient == null) continue;

                // El consumo se descuenta SIEMPRE, aunque deje el stock en negativo:
                // el movimiento queda registrado y el admin ve el déficit como alerta.
                // El catch es solo defensivo: un error de inventario nunca bloquea la venta.
                try {
                    movementInventoryService.applyStockChange(
                            ingredient, MovementTypeInventory.SALIDA_VENTA, totalQty, true);
                    productInventoryRepository.save(ingredient);

                    MovementInventory mov = new MovementInventory();
                    mov.setProductInventory(ingredient);
                    mov.setTipo(MovementTypeInventory.SALIDA_VENTA);
                    mov.setCantidad(totalQty);
                    mov.setFecha(java.time.LocalDateTime.now());
                    mov.setSaleId(saleId);
                    mov.setRazon("Venta automática - pedido " + order.getCode());
                    movementInventoryRepository.save(mov);
                } catch (Exception e) {
                    System.err.println("[INVENTARIO] No se pudo descontar '"
                            + ingredient.getName() + "' en venta " + saleId + ": " + e.getMessage());
                }
            }
        }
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
