package com.delulufoods.notification.controller;

import com.delulufoods.notification.dto.request.SendEmailRequest;
import com.delulufoods.notification.dto.request.SendNotificationRequest;
import com.delulufoods.notification.dto.response.ApiResponse;
import com.delulufoods.notification.dto.response.NotificationResponse;
import com.delulufoods.notification.service.EmailService;
import com.delulufoods.notification.service.NotificationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * REST Controller for Notification operations.
 *
 * Base URL: /api/v1/notifications
 *
 * USER (any authenticated role):
 *   GET    /                       - Get my notification inbox
 *   GET    /unread-count           - Count unread notifications
 *   PUT    /{id}/read              - Mark single notification as read
 *   PUT    /mark-all-read          - Mark all notifications as read
 *
 * ADMIN / INTERNAL:
 *   POST   /send                   - Create and send a notification
 *   POST   /email/send             - Send an email directly
 */
@RestController
@RequestMapping("/api/v1/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;
    private final EmailService emailService;

    // ─── User: Inbox ──────────────────────────────────────────────────────────

    @GetMapping
    public ResponseEntity<ApiResponse<Page<NotificationResponse>>> getMyNotifications(
            @RequestHeader("X-Delulu-User-Id") Long recipientId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        Page<NotificationResponse> notifications = notificationService.getMyNotifications(
                recipientId,
                PageRequest.of(page, size, Sort.by("createdAt").descending()));
        return ResponseEntity.ok(ApiResponse.success("Notifications fetched.", notifications));
    }

    @GetMapping("/unread-count")
    public ResponseEntity<ApiResponse<Map<String, Long>>> getUnreadCount(
            @RequestHeader("X-Delulu-User-Id") Long recipientId) {

        long count = notificationService.getUnreadCount(recipientId);
        return ResponseEntity.ok(ApiResponse.success("Unread count.", Map.of("unreadCount", count)));
    }

    // ─── User: Mark Read ──────────────────────────────────────────────────────

    @PutMapping("/{notificationId}/read")
    public ResponseEntity<ApiResponse<Void>> markAsRead(
            @RequestHeader("X-Delulu-User-Id") Long recipientId,
            @PathVariable Long notificationId) {

        notificationService.markAsRead(notificationId, recipientId);
        return ResponseEntity.ok(ApiResponse.success("Notification marked as read."));
    }

    @PutMapping("/mark-all-read")
    public ResponseEntity<ApiResponse<Void>> markAllAsRead(
            @RequestHeader("X-Delulu-User-Id") Long recipientId) {

        notificationService.markAllAsRead(recipientId);
        return ResponseEntity.ok(ApiResponse.success("All notifications marked as read."));
    }

    // ─── Admin / Internal: Send Notification ──────────────────────────────────

    @PostMapping("/send")
    public ResponseEntity<ApiResponse<NotificationResponse>> send(
            @RequestHeader("X-Delulu-User-Role") String role,
            @Valid @RequestBody SendNotificationRequest request) {

        if (!"ADMIN".equals(role)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(ApiResponse.error("Only admins can push notifications.", 403));
        }
        NotificationResponse response = notificationService.sendNotification(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Notification sent.", response));
    }

    // ─── Admin: Send Email ────────────────────────────────────────────────────

    @PostMapping("/email/send")
    public ResponseEntity<ApiResponse<Void>> sendEmail(
            @RequestHeader("X-Delulu-User-Role") String role,
            @Valid @RequestBody SendEmailRequest request) {

        if (!"ADMIN".equals(role)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(ApiResponse.error("Admin access required.", 403));
        }
        emailService.sendTemplateEmail(
                request.getRecipientEmail(),
                request.getSubject(),
                request.getTemplateName(),
                request.getTemplateVariables()
        );
        return ResponseEntity.ok(ApiResponse.success(
                "Email queued for delivery to " + request.getRecipientEmail() + "."));
    }
}
