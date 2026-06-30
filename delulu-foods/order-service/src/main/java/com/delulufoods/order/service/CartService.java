package com.delulufoods.order.service;

import com.delulufoods.order.client.RestaurantClient;
import com.delulufoods.order.client.dto.MenuItemDto;
import com.delulufoods.order.client.dto.RestaurantDto;
import com.delulufoods.order.dto.request.AddToCartRequest;
import com.delulufoods.order.dto.response.CartItemResponse;
import com.delulufoods.order.dto.response.CartResponse;
import com.delulufoods.order.entity.Cart;
import com.delulufoods.order.entity.CartItem;
import com.delulufoods.order.exception.OrderException;
import com.delulufoods.order.repository.CartRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class CartService {

    private final CartRepository cartRepository;
    private final RestaurantClient restaurantClient;

    // Fixed fees — in production these would come from a config service
    private static final double PLATFORM_FEE = 5.0;
    private static final double TAX_RATE      = 0.05;  // 5% GST

    // ─── Add item to cart ─────────────────────────────────────────────────────

    public CartResponse addItem(Long customerId, AddToCartRequest request) {
        // Fetch item details from restaurant-service
        MenuItemDto menuItem = restaurantClient.getMenuItem(request.getMenuItemId());

        if (!Boolean.TRUE.equals(menuItem.getIsAvailable())) {
            throw new OrderException("This item is currently unavailable.", HttpStatus.BAD_REQUEST);
        }

        // Validate item belongs to the specified restaurant
        RestaurantDto restaurant = restaurantClient.getRestaurant(request.getRestaurantId());

        if (!Boolean.TRUE.equals(restaurant.getIsCurrentlyOpen())) {
            throw new OrderException(
                "This restaurant is currently closed. Try again during operating hours.",
                HttpStatus.BAD_REQUEST
            );
        }

        Cart cart = cartRepository.findByCustomerId(customerId).orElse(null);

        // If cart exists for a different restaurant, clear it first
        if (cart != null && !cart.getRestaurantId().equals(request.getRestaurantId())) {
            cartRepository.delete(cart);
            cart = null;
            log.info("Cleared previous cart for customerId={} (different restaurant)", customerId);
        }

        if (cart == null) {
            cart = Cart.builder()
                    .customerId(customerId)
                    .restaurantId(request.getRestaurantId())
                    .restaurantName(restaurant.getName())
                    .build();
        }

        // Check if item already in cart → update quantity
        Cart finalCart = cart;
        CartItem existingItem = cart.getItems().stream()
                .filter(i -> i.getMenuItemId().equals(request.getMenuItemId()))
                .findFirst().orElse(null);

        if (existingItem != null) {
            int newQty = existingItem.getQuantity() + request.getQuantity();
            if (newQty > 10) {
                throw new OrderException("You can add a maximum of 10 units of an item.", HttpStatus.BAD_REQUEST);
            }
            existingItem.setQuantity(newQty);
        } else {
            CartItem newItem = CartItem.builder()
                    .cart(finalCart)
                    .menuItemId(menuItem.getId())
                    .itemName(menuItem.getName())
                    .originalPrice(menuItem.getPrice())
                    .effectivePrice(menuItem.getEffectivePrice())
                    .quantity(request.getQuantity())
                    .imageUrl(menuItem.getImageUrl())
                    .foodType(menuItem.getFoodType())
                    .build();
            cart.getItems().add(newItem);
        }

        cart = cartRepository.save(cart);
        return buildCartResponse(cart, restaurant);
    }

    // ─── Update item quantity ─────────────────────────────────────────────────

    public CartResponse updateQuantity(Long customerId, Long menuItemId, Integer quantity) {
        Cart cart = getCartOrThrow(customerId);

        if (quantity == 0) {
            return removeItem(customerId, menuItemId);
        }

        if (quantity > 10) {
            throw new OrderException("Maximum 10 units per item allowed.", HttpStatus.BAD_REQUEST);
        }

        cart.getItems().stream()
                .filter(i -> i.getMenuItemId().equals(menuItemId))
                .findFirst()
                .orElseThrow(() -> new OrderException("Item not found in cart.", HttpStatus.NOT_FOUND))
                .setQuantity(quantity);

        cart = cartRepository.save(cart);
        RestaurantDto restaurant = restaurantClient.getRestaurant(cart.getRestaurantId());
        return buildCartResponse(cart, restaurant);
    }

    // ─── Remove item ──────────────────────────────────────────────────────────

    public CartResponse removeItem(Long customerId, Long menuItemId) {
        Cart cart = getCartOrThrow(customerId);

        cart.getItems().removeIf(i -> i.getMenuItemId().equals(menuItemId));

        if (cart.getItems().isEmpty()) {
            cartRepository.delete(cart);
            return CartResponse.builder()
                    .customerId(customerId)
                    .items(java.util.List.of())
                    .subtotal(0.0).totalAmount(0.0)
                    .build();
        }

        cart = cartRepository.save(cart);
        RestaurantDto restaurant = restaurantClient.getRestaurant(cart.getRestaurantId());
        return buildCartResponse(cart, restaurant);
    }

    // ─── Get cart ─────────────────────────────────────────────────────────────

    @Transactional(readOnly = true)
    public CartResponse getCart(Long customerId) {
        Cart cart = cartRepository.findByCustomerId(customerId)
                .orElse(null);

        if (cart == null || cart.getItems().isEmpty()) {
            return CartResponse.builder()
                    .customerId(customerId)
                    .items(java.util.List.of())
                    .subtotal(0.0).totalAmount(0.0)
                    .build();
        }

        RestaurantDto restaurant = restaurantClient.getRestaurant(cart.getRestaurantId());
        return buildCartResponse(cart, restaurant);
    }

    // ─── Clear cart ───────────────────────────────────────────────────────────

    public void clearCart(Long customerId) {
        cartRepository.deleteByCustomerId(customerId);
    }

    // ─── Internal use: get cart entity ───────────────────────────────────────

    public Cart getCartOrThrow(Long customerId) {
        return cartRepository.findByCustomerId(customerId)
                .orElseThrow(() -> new OrderException("Your cart is empty.", HttpStatus.NOT_FOUND));
    }

    // ─── Private helpers ──────────────────────────────────────────────────────

    private CartResponse buildCartResponse(Cart cart, RestaurantDto restaurant) {
        double subtotal = cart.getSubtotal();
        double deliveryFee = restaurant.getDeliveryFee() != null ? restaurant.getDeliveryFee() : 30.0;
        double tax = Math.round(subtotal * TAX_RATE * 100.0) / 100.0;
        double total = subtotal + deliveryFee + PLATFORM_FEE + tax;

        return CartResponse.builder()
                .cartId(cart.getId())
                .customerId(cart.getCustomerId())
                .restaurantId(cart.getRestaurantId())
                .restaurantName(cart.getRestaurantName())
                .items(cart.getItems().stream().map(this::mapCartItem).collect(Collectors.toList()))
                .subtotal(Math.round(subtotal * 100.0) / 100.0)
                .deliveryFee(deliveryFee)
                .platformFee(PLATFORM_FEE)
                .taxAmount(tax)
                .totalAmount(Math.round(total * 100.0) / 100.0)
                .totalItemCount(cart.getTotalItemCount())
                .build();
    }

    private CartItemResponse mapCartItem(CartItem item) {
        return CartItemResponse.builder()
                .cartItemId(item.getId())
                .menuItemId(item.getMenuItemId())
                .itemName(item.getItemName())
                .originalPrice(item.getOriginalPrice())
                .effectivePrice(item.getEffectivePrice())
                .quantity(item.getQuantity())
                .itemTotal(item.getItemTotal())
                .imageUrl(item.getImageUrl())
                .foodType(item.getFoodType())
                .build();
    }
}
