package com.delulufoods.order.service;

import com.delulufoods.order.client.RestaurantClient;
import com.delulufoods.order.client.dto.RestaurantDto;
import com.delulufoods.order.dto.request.PlaceOrderRequest;
import com.delulufoods.order.dto.request.UpdateOrderStatusRequest;
import com.delulufoods.order.dto.response.OrderItemResponse;
import com.delulufoods.order.dto.response.OrderResponse;
import com.delulufoods.order.entity.*;
import com.delulufoods.order.exception.OrderException;
import com.delulufoods.order.repository.FoodOrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class OrderService {

    private final FoodOrderRepository orderRepository;
    private final CartService cartService;
    private final RestaurantClient restaurantClient;

    private static final double PLATFORM_FEE = 5.0;
    private static final double TAX_RATE     = 0.05;
    private static final AtomicLong orderCounter = new AtomicLong(0);

    // ─── Place Order ──────────────────────────────────────────────────────────

    public OrderResponse placeOrder(Long customerId, PlaceOrderRequest request,
                                    String deliveryAddressLine, String deliveryCity,
                                    String deliveryPincode, Double lat, Double lng) {

        Cart cart = cartService.getCartOrThrow(customerId);

        if (cart.getItems().isEmpty()) {
            throw new OrderException("Cannot place an order with an empty cart.", HttpStatus.BAD_REQUEST);
        }

        RestaurantDto restaurant = restaurantClient.getRestaurant(cart.getRestaurantId());

        if (!Boolean.TRUE.equals(restaurant.getIsCurrentlyOpen())) {
            throw new OrderException("This restaurant is currently closed.", HttpStatus.BAD_REQUEST);
        }

        double subtotal = cart.getSubtotal();

        if (subtotal < restaurant.getMinimumOrderValue()) {
            throw new OrderException(
                String.format("Minimum order value is ₹%.0f. Add ₹%.0f more to continue.",
                    restaurant.getMinimumOrderValue(),
                    restaurant.getMinimumOrderValue() - subtotal),
                HttpStatus.BAD_REQUEST
            );
        }

        double deliveryFee = restaurant.getDeliveryFee() != null ? restaurant.getDeliveryFee() : 30.0;
        double tax         = Math.round(subtotal * TAX_RATE * 100.0) / 100.0;
        double discount    = 0.0; // Coupon logic can expand here
        double finalAmount = subtotal + deliveryFee + PLATFORM_FEE + tax - discount;

        // Build order items from cart items
        FoodOrder order = FoodOrder.builder()
                .orderNumber(generateOrderNumber())
                .customerId(customerId)
                .restaurantId(cart.getRestaurantId())
                .restaurantName(cart.getRestaurantName())
                .deliveryAddressLine(deliveryAddressLine)
                .deliveryCity(deliveryCity)
                .deliveryPincode(deliveryPincode)
                .deliveryLatitude(lat)
                .deliveryLongitude(lng)
                .itemsTotal(Math.round(subtotal * 100.0) / 100.0)
                .deliveryFee(deliveryFee)
                .platformFee(PLATFORM_FEE)
                .taxAmount(tax)
                .discountAmount(discount)
                .finalAmount(Math.round(finalAmount * 100.0) / 100.0)
                .status(FoodOrder.OrderStatus.PENDING)
                .paymentMethod(request.getPaymentMethod())
                .paymentStatus(FoodOrder.PaymentStatus.PENDING)
                .cookingInstructions(request.getCookingInstructions())
                .estimatedDeliveryAt(LocalDateTime.now().plusMinutes(45))
                .build();

        // Add order items (price snapshot)
        List<OrderItem> orderItems = cart.getItems().stream().map(cartItem ->
            OrderItem.builder()
                    .order(order)
                    .menuItemId(cartItem.getMenuItemId())
                    .itemName(cartItem.getItemName())
                    .priceAtOrderTime(cartItem.getEffectivePrice())
                    .quantity(cartItem.getQuantity())
                    .itemTotal(cartItem.getItemTotal())
                    .imageUrl(cartItem.getImageUrl())
                    .foodType(cartItem.getFoodType())
                    .build()
        ).collect(Collectors.toList());

        order.setOrderItems(orderItems);

        // For COD, confirm immediately
        if (request.getPaymentMethod() == FoodOrder.PaymentMethod.COD) {
            order.setPaymentStatus(FoodOrder.PaymentStatus.PENDING);
            order.setStatus(FoodOrder.OrderStatus.CONFIRMED);
        }

        FoodOrder savedOrder = orderRepository.save(order);

        // Clear cart after successful order placement
        cartService.clearCart(customerId);

        log.info("Order placed: orderNumber={}, customerId={}, restaurantId={}",
                savedOrder.getOrderNumber(), customerId, cart.getRestaurantId());

        return mapToResponse(savedOrder);
    }

    // ─── Order status update (restaurant / rider) ─────────────────────────────

    public OrderResponse updateOrderStatus(Long orderId, Long actorId, String role,
                                           UpdateOrderStatusRequest request) {
        FoodOrder order = orderRepository.findById(orderId)
                .orElseThrow(() -> new OrderException("Order not found.", HttpStatus.NOT_FOUND));

        validateStatusTransition(order.getStatus(), request.getStatus(), role);

        order.setStatus(request.getStatus());

        if (request.getStatus() == FoodOrder.OrderStatus.CANCELLED) {
            order.setCancellationReason(request.getCancellationReason());
            order.setCancelledAt(LocalDateTime.now());
            order.setPaymentStatus(FoodOrder.PaymentStatus.REFUNDED);
        }

        if (request.getStatus() == FoodOrder.OrderStatus.DELIVERED) {
            order.setActualDeliveryAt(LocalDateTime.now());
            order.setPaymentStatus(FoodOrder.PaymentStatus.PAID);
        }

        log.info("Order {} status updated to {} by role={}, actorId={}",
                order.getOrderNumber(), request.getStatus(), role, actorId);

        return mapToResponse(orderRepository.save(order));
    }

    // ─── Customer cancel order ────────────────────────────────────────────────

    public OrderResponse cancelOrder(Long customerId, Long orderId, String reason) {
        FoodOrder order = orderRepository.findByIdAndCustomerId(orderId, customerId)
                .orElseThrow(() -> new OrderException("Order not found.", HttpStatus.NOT_FOUND));

        // Can only cancel if not yet out for delivery
        List<FoodOrder.OrderStatus> cancellableStatuses = List.of(
                FoodOrder.OrderStatus.PENDING,
                FoodOrder.OrderStatus.CONFIRMED
        );

        if (!cancellableStatuses.contains(order.getStatus())) {
            throw new OrderException(
                "Order cannot be cancelled at this stage (status: " + order.getStatus() + ").",
                HttpStatus.BAD_REQUEST
            );
        }

        order.setStatus(FoodOrder.OrderStatus.CANCELLED);
        order.setCancellationReason(reason);
        order.setCancelledAt(LocalDateTime.now());
        order.setPaymentStatus(FoodOrder.PaymentStatus.REFUNDED);

        return mapToResponse(orderRepository.save(order));
    }

    // ─── Get order history ────────────────────────────────────────────────────

    @Transactional(readOnly = true)
    public Page<OrderResponse> getOrderHistory(Long customerId, Pageable pageable) {
        return orderRepository
                .findByCustomerIdOrderByCreatedAtDesc(customerId, pageable)
                .map(this::mapToResponse);
    }

    @Transactional(readOnly = true)
    public OrderResponse getOrderDetails(Long customerId, Long orderId) {
        FoodOrder order = orderRepository.findByIdAndCustomerId(orderId, customerId)
                .orElseThrow(() -> new OrderException("Order not found.", HttpStatus.NOT_FOUND));
        return mapToResponse(order);
    }

    // ─── Restaurant dashboard ─────────────────────────────────────────────────

    @Transactional(readOnly = true)
    public Page<OrderResponse> getRestaurantOrders(Long restaurantId,
                                                    FoodOrder.OrderStatus status,
                                                    Pageable pageable) {
        Page<FoodOrder> orders = (status != null)
                ? orderRepository.findByRestaurantIdAndStatusOrderByCreatedAtDesc(restaurantId, status, pageable)
                : orderRepository.findByRestaurantIdOrderByCreatedAtDesc(restaurantId, pageable);
        return orders.map(this::mapToResponse);
    }

    // ─── Assign delivery agent ────────────────────────────────────────────────

    public OrderResponse assignDeliveryAgent(Long orderId, Long agentId, String agentName) {
        FoodOrder order = orderRepository.findById(orderId)
                .orElseThrow(() -> new OrderException("Order not found.", HttpStatus.NOT_FOUND));

        if (order.getStatus() != FoodOrder.OrderStatus.READY_FOR_PICKUP) {
            throw new OrderException("Order is not ready for pickup yet.", HttpStatus.BAD_REQUEST);
        }

        order.setDeliveryAgentId(agentId);
        order.setDeliveryAgentName(agentName);
        order.setStatus(FoodOrder.OrderStatus.OUT_FOR_DELIVERY);

        return mapToResponse(orderRepository.save(order));
    }

    // ─── Private helpers ──────────────────────────────────────────────────────

    /**
     * Generates a human-readable order number: DLF-YYYYMMDD-NNNNN
     */
    private String generateOrderNumber() {
        String date = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        long seq = orderCounter.incrementAndGet();
        return String.format("DLF-%s-%05d", date, seq);
    }

    /**
     * Ensures a status transition is valid for the given role.
     */
    private void validateStatusTransition(FoodOrder.OrderStatus current,
                                          FoodOrder.OrderStatus next, String role) {
        switch (role) {
            case "CHEF" -> {
                if (current == FoodOrder.OrderStatus.CONFIRMED && next == FoodOrder.OrderStatus.PREPARING) return;
                if (current == FoodOrder.OrderStatus.PREPARING && next == FoodOrder.OrderStatus.READY_FOR_PICKUP) return;
                if (next == FoodOrder.OrderStatus.CANCELLED) return;
                throw new OrderException("Invalid status transition for chef: " + current + " → " + next, HttpStatus.BAD_REQUEST);
            }
            case "RIDER" -> {
                if (current == FoodOrder.OrderStatus.OUT_FOR_DELIVERY && next == FoodOrder.OrderStatus.DELIVERED) return;
                throw new OrderException("Invalid status transition for rider: " + current + " → " + next, HttpStatus.BAD_REQUEST);
            }
            case "ADMIN" -> {
                // Admin can make any transition
            }
            default -> throw new OrderException("Unauthorized status update.", HttpStatus.FORBIDDEN);
        }
    }

    private OrderResponse mapToResponse(FoodOrder order) {
        return OrderResponse.builder()
                .id(order.getId())
                .orderNumber(order.getOrderNumber())
                .customerId(order.getCustomerId())
                .restaurantId(order.getRestaurantId())
                .restaurantName(order.getRestaurantName())
                .orderItems(order.getOrderItems().stream().map(i ->
                    OrderItemResponse.builder()
                        .menuItemId(i.getMenuItemId())
                        .itemName(i.getItemName())
                        .priceAtOrderTime(i.getPriceAtOrderTime())
                        .quantity(i.getQuantity())
                        .itemTotal(i.getItemTotal())
                        .imageUrl(i.getImageUrl())
                        .foodType(i.getFoodType())
                        .build()
                ).collect(Collectors.toList()))
                .deliveryAddressLine(order.getDeliveryAddressLine())
                .deliveryCity(order.getDeliveryCity())
                .deliveryPincode(order.getDeliveryPincode())
                .itemsTotal(order.getItemsTotal())
                .deliveryFee(order.getDeliveryFee())
                .platformFee(order.getPlatformFee())
                .taxAmount(order.getTaxAmount())
                .discountAmount(order.getDiscountAmount())
                .finalAmount(order.getFinalAmount())
                .status(order.getStatus())
                .paymentMethod(order.getPaymentMethod())
                .paymentStatus(order.getPaymentStatus())
                .paymentTransactionId(order.getPaymentTransactionId())
                .deliveryAgentId(order.getDeliveryAgentId())
                .deliveryAgentName(order.getDeliveryAgentName())
                .estimatedDeliveryAt(order.getEstimatedDeliveryAt())
                .actualDeliveryAt(order.getActualDeliveryAt())
                .cookingInstructions(order.getCookingInstructions())
                .cancellationReason(order.getCancellationReason())
                .isRated(order.getIsRated())
                .createdAt(order.getCreatedAt())
                .build();
    }
}
