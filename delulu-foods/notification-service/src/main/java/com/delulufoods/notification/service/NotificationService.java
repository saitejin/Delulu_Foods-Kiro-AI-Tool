package com.delulufoods.notification.service;

import com.delulufoods.notification.dto.request.SendNotificationRequest;
import com.delulufoods.notification.dto.response.NotificationResponse;
import com.delulufoods.notification.entity.Notification;
import com.delulufoods.notification.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

/**
 * Manages in-app notifications.
 * Creates, retrieves, and marks notifications as read.
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final EmailService emailService;

    // ─── Send / Create Notification ──────────────────────────────────────────

    /**
     * Creates an in-app notification. Can also trigger an email if needed.
     */
    public NotificationResponse sendNotification(SendNotificationRequest request) {
        Notification notification = Notification.builder()
                .recipientId(request.getRecipientId())
                .type(request.getType())
                .title(request.getTitle())
                .message(request.getMessage())
                .referenceId(request.getReferenceId())
                .referenceType(request.getReferenceType())
                .isRead(false)
                .build();

        notification = notificationRepository.save(notification);
        log.info("Notification created: type={}, recipientId={}", request.getType(), request.getRecipientId());
        return mapToResponse(notification);
    }

    /**
     * Sends a batch of order-lifecycle notifications to customer + chef simultaneously.
     */
    public void sendOrderNotifications(Long customerId, Long restaurantOwnerId,
                                        String orderNumber, Notification.NotificationType type,
                                        String customerMessage, String chefMessage) {
        // Notify customer
        notificationRepository.save(Notification.builder()
                .recipientId(customerId)
                .type(type)
                .title(buildTitle(type))
                .message(customerMessage)
                .referenceType("ORDER")
                .build());

        // Notify chef/restaurant owner
        if (restaurantOwnerId != null && chefMessage != null) {
            notificationRepository.save(Notification.builder()
                    .recipientId(restaurantOwnerId)
                    .type(type)
                    .title(buildTitle(type))
                    .message(chefMessage)
                    .referenceType("ORDER")
                    .build());
        }
    }

    // ─── Fetch ────────────────────────────────────────────────────────────────

    @Transactional(readOnly = true)
    public Page<NotificationResponse> getMyNotifications(Long recipientId, Pageable pageable) {
        return notificationRepository
                .findByRecipientIdOrderByCreatedAtDesc(recipientId, pageable)
                .map(this::mapToResponse);
    }

    @Transactional(readOnly = true)
    public long getUnreadCount(Long recipientId) {
        return notificationRepository.countByRecipientIdAndIsRead(recipientId, false);
    }

    // ─── Mark as Read ─────────────────────────────────────────────────────────

    public void markAsRead(Long notificationId, Long recipientId) {
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Notification not found."));

        if (!notification.getRecipientId().equals(recipientId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "You cannot mark another user's notification as read.");
        }
        notificationRepository.markAsRead(notificationId);
    }

    public void markAllAsRead(Long recipientId) {
        notificationRepository.markAllAsRead(recipientId);
    }

    // ─── Private Helpers ─────────────────────────────────────────────────────

    private String buildTitle(Notification.NotificationType type) {
        return switch (type) {
            case ORDER_PLACED           -> "Order Placed!";
            case ORDER_CONFIRMED        -> "Order Confirmed!";
            case ORDER_PREPARING        -> "Kitchen is Cooking!";
            case ORDER_READY            -> "Order Ready for Pickup";
            case ORDER_OUT_FOR_DELIVERY -> "Your Order is on the Way!";
            case ORDER_DELIVERED        -> "Order Delivered!";
            case ORDER_CANCELLED        -> "Order Cancelled";
            case PAYMENT_SUCCESS        -> "Payment Successful";
            case PAYMENT_FAILED         -> "Payment Failed";
            case REFUND_PROCESSED       -> "Refund Processed";
            case RESTAURANT_APPROVED    -> "Restaurant Approved!";
            case NEW_ORDER_FOR_RESTAURANT -> "New Order Received!";
            case RIDER_ASSIGNED         -> "Rider Assigned";
            case PROMOTIONAL            -> "Special Offer for You!";
            default                     -> "Delulu Foods Update";
        };
    }

    private NotificationResponse mapToResponse(Notification n) {
        return NotificationResponse.builder()
                .id(n.getId())
                .recipientId(n.getRecipientId())
                .type(n.getType())
                .title(n.getTitle())
                .message(n.getMessage())
                .referenceId(n.getReferenceId())
                .referenceType(n.getReferenceType())
                .isRead(n.getIsRead())
                .createdAt(n.getCreatedAt())
                .readAt(n.getReadAt())
                .build();
    }
}
