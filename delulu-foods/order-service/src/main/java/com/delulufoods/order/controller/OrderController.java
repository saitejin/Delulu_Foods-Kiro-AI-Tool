package com.delulufoods.order.controller;

import com.delulufoods.order.dto.request.PlaceOrderRequest;
import com.delulufoods.order.dto.request.UpdateOrderStatusRequest;
import com.delulufoods.order.dto.response.ApiResponse;
import com.delulufoods.order.dto.response.OrderResponse;
import com.delulufoods.order.entity.FoodOrder;
import com.delulufoods.order.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST Controller for Order operations.
 *
 * Base URL: /api/v1/orders
 *
 * CUSTOMER:
 *   POST   /                          - Place order
 *   GET    /my-orders                 - Order history
 *   GET    /{orderId}                 - Order details
 *   PUT    /{orderId}/cancel          - Cancel order
 *
 * CHEF / ADMIN:
 *   GET    /restaurant/{restaurantId} - Restaurant order dashboard
 *   PUT    /{orderId}/status          - Update order status
 *
 * ADMIN:
 *   PUT    /{orderId}/assign-rider    - Assign delivery agent
 */
@RestController
@RequestMapping("/api/v1/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    // ─── Customer ─────────────────────────────────────────────────────────────

    /**
     * Place an order from cart.
     * Address details are passed as request params (resolved from user-service in real integration).
     * For simplicity they're passed directly here.
     */
    @PostMapping
    public ResponseEntity<ApiResponse<OrderResponse>> placeOrder(
            @RequestHeader("X-Delulu-User-Id") Long customerId,
            @Valid @RequestBody PlaceOrderRequest request,
            @RequestParam String addressLine,
            @RequestParam String city,
            @RequestParam String pincode,
            @RequestParam(required = false) Double lat,
            @RequestParam(required = false) Double lng) {

        OrderResponse order = orderService.placeOrder(
                customerId, request, addressLine, city, pincode, lat, lng);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Order placed! We're hungry to serve you.", order));
    }

    @GetMapping("/my-orders")
    public ResponseEntity<ApiResponse<Page<OrderResponse>>> getMyOrders(
            @RequestHeader("X-Delulu-User-Id") Long customerId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        return ResponseEntity.ok(ApiResponse.success("Order history fetched.",
                orderService.getOrderHistory(customerId,
                        PageRequest.of(page, size, Sort.by("createdAt").descending()))));
    }

    @GetMapping("/{orderId}")
    public ResponseEntity<ApiResponse<OrderResponse>> getOrder(
            @RequestHeader("X-Delulu-User-Id") Long customerId,
            @PathVariable Long orderId) {

        return ResponseEntity.ok(ApiResponse.success("Order details.",
                orderService.getOrderDetails(customerId, orderId)));
    }

    @PutMapping("/{orderId}/cancel")
    public ResponseEntity<ApiResponse<OrderResponse>> cancelOrder(
            @RequestHeader("X-Delulu-User-Id") Long customerId,
            @PathVariable Long orderId,
            @RequestParam(required = false) String reason) {

        return ResponseEntity.ok(ApiResponse.success("Order cancelled. Refund will be processed shortly.",
                orderService.cancelOrder(customerId, orderId, reason)));
    }

    // ─── Chef / Restaurant ────────────────────────────────────────────────────

    @GetMapping("/restaurant/{restaurantId}")
    public ResponseEntity<ApiResponse<Page<OrderResponse>>> getRestaurantOrders(
            @PathVariable Long restaurantId,
            @RequestParam(required = false) FoodOrder.OrderStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        return ResponseEntity.ok(ApiResponse.success("Restaurant orders.",
                orderService.getRestaurantOrders(restaurantId, status,
                        PageRequest.of(page, size, Sort.by("createdAt").descending()))));
    }

    @PutMapping("/{orderId}/status")
    public ResponseEntity<ApiResponse<OrderResponse>> updateStatus(
            @RequestHeader("X-Delulu-User-Id") Long actorId,
            @RequestHeader("X-Delulu-User-Role") String role,
            @PathVariable Long orderId,
            @Valid @RequestBody UpdateOrderStatusRequest request) {

        return ResponseEntity.ok(ApiResponse.success("Order status updated.",
                orderService.updateOrderStatus(orderId, actorId, role, request)));
    }

    // ─── Admin ────────────────────────────────────────────────────────────────

    @PutMapping("/{orderId}/assign-rider")
    public ResponseEntity<ApiResponse<OrderResponse>> assignRider(
            @RequestHeader("X-Delulu-User-Role") String role,
            @PathVariable Long orderId,
            @RequestParam Long agentId,
            @RequestParam String agentName) {

        if (!"ADMIN".equals(role)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(ApiResponse.error("Only admins can assign riders.", 403));
        }
        return ResponseEntity.ok(ApiResponse.success("Rider assigned.",
                orderService.assignDeliveryAgent(orderId, agentId, agentName)));
    }
}
