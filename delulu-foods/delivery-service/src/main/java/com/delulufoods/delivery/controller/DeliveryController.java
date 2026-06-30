package com.delulufoods.delivery.controller;

import com.delulufoods.delivery.dto.request.CreateTrackingRequest;
import com.delulufoods.delivery.dto.request.RegisterAgentRequest;
import com.delulufoods.delivery.dto.request.UpdateLocationRequest;
import com.delulufoods.delivery.dto.response.ApiResponse;
import com.delulufoods.delivery.dto.response.DeliveryAgentResponse;
import com.delulufoods.delivery.dto.response.TrackingResponse;
import com.delulufoods.delivery.entity.DeliveryAgent;
import com.delulufoods.delivery.entity.DeliveryTracking;
import com.delulufoods.delivery.entity.TrackingEvent;
import com.delulufoods.delivery.service.DeliveryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

/**
 * REST Controller for Delivery operations.
 *
 * Base URL: /api/v1/delivery
 *
 * RIDER:
 *   POST   /agents/register           - Register as delivery agent
 *   PUT    /agents/status             - Go online / offline
 *   PUT    /agents/location           - Update real-time GPS location
 *   GET    /agents/me                 - Get own profile
 *
 * CUSTOMER:
 *   GET    /tracking/{orderId}        - Track a live order
 *
 * ADMIN:
 *   POST   /tracking                  - Create tracking record for a new order
 *   PUT    /tracking/{orderId}/status - Advance tracking status
 *   GET    /agents/available          - List all online agents
 */
@RestController
@RequestMapping("/api/v1/delivery")
@RequiredArgsConstructor
public class DeliveryController {

    private final DeliveryService deliveryService;

    // ─── Agent Registration ───────────────────────────────────────────────────

    @PostMapping("/agents/register")
    public ResponseEntity<ApiResponse<DeliveryAgentResponse>> register(
            @RequestHeader("X-Delulu-User-Id") Long accountId,
            @RequestHeader("X-Delulu-User-Role") String role,
            @Valid @RequestBody RegisterAgentRequest request) {

        if (!"RIDER".equals(role)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(ApiResponse.error("Only riders can register as delivery agents.", 403));
        }

        DeliveryAgent agent = deliveryService.registerAgent(
                accountId,
                request.getFullName(),
                request.getPhone(),
                request.getVehicleNumber(),
                request.getVehicleType()
        );
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Delivery agent profile created!", mapAgent(agent)));
    }

    // ─── Status Toggle ────────────────────────────────────────────────────────

    @PutMapping("/agents/status")
    public ResponseEntity<ApiResponse<DeliveryAgentResponse>> updateStatus(
            @RequestHeader("X-Delulu-User-Id") Long accountId,
            @RequestParam DeliveryAgent.AgentStatus status) {

        DeliveryAgent agent = deliveryService.updateAgentStatus(accountId, status);
        return ResponseEntity.ok(ApiResponse.success(
                "Status updated to " + status + ".", mapAgent(agent)));
    }

    // ─── Location Update ──────────────────────────────────────────────────────

    @PutMapping("/agents/location")
    public ResponseEntity<ApiResponse<Void>> updateLocation(
            @RequestHeader("X-Delulu-User-Id") Long accountId,
            @Valid @RequestBody UpdateLocationRequest request) {

        deliveryService.updateLocation(accountId, request.getLatitude(), request.getLongitude());
        return ResponseEntity.ok(ApiResponse.success("Location updated."));
    }

    // ─── Get Own Profile ──────────────────────────────────────────────────────

    @GetMapping("/agents/me")
    public ResponseEntity<ApiResponse<DeliveryAgentResponse>> getMyProfile(
            @RequestHeader("X-Delulu-User-Id") Long accountId) {

        // Re-use the findByAccountId from service — expose via a thin wrapper here
        DeliveryAgent agent = deliveryService.getAgentProfile(accountId);
        return ResponseEntity.ok(ApiResponse.success("Agent profile fetched.", mapAgent(agent)));
    }

    // ─── Available Agents (Admin) ─────────────────────────────────────────────

    @GetMapping("/agents/available")
    public ResponseEntity<ApiResponse<List<DeliveryAgentResponse>>> getAvailableAgents(
            @RequestHeader("X-Delulu-User-Role") String role) {

        if (!"ADMIN".equals(role)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(ApiResponse.error("Admin access required.", 403));
        }
        List<DeliveryAgentResponse> agents = deliveryService.getAvailableAgents()
                .stream().map(this::mapAgent).collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponse.success("Available agents fetched.", agents));
    }

    // ─── Tracking ─────────────────────────────────────────────────────────────

    @PostMapping("/tracking")
    public ResponseEntity<ApiResponse<TrackingResponse>> createTracking(
            @RequestHeader("X-Delulu-User-Role") String role,
            @Valid @RequestBody CreateTrackingRequest request) {

        // Called internally by order-service or admin after order placement
        if (!"ADMIN".equals(role) && !"CHEF".equals(role)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(ApiResponse.error("Access denied.", 403));
        }

        DeliveryTracking tracking = deliveryService.createTracking(
                request.getOrderId(),
                request.getOrderNumber(),
                request.getDestinationLatitude(),
                request.getDestinationLongitude(),
                request.getDestinationAddress()
        );
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Tracking created.", mapTracking(tracking)));
    }

    @GetMapping("/tracking/{orderId}")
    public ResponseEntity<ApiResponse<TrackingResponse>> getTracking(
            @PathVariable Long orderId) {

        DeliveryTracking tracking = deliveryService.getTrackingByOrder(orderId);
        return ResponseEntity.ok(ApiResponse.success("Tracking info fetched.", mapTracking(tracking)));
    }

    @PutMapping("/tracking/{orderId}/status")
    public ResponseEntity<ApiResponse<TrackingResponse>> updateTrackingStatus(
            @RequestHeader("X-Delulu-User-Role") String role,
            @PathVariable Long orderId,
            @RequestParam DeliveryTracking.TrackingStatus status,
            @RequestParam(required = false) String agentName) {

        DeliveryTracking tracking = deliveryService.updateTrackingStatus(orderId, status, agentName);
        return ResponseEntity.ok(ApiResponse.success("Tracking status updated.", mapTracking(tracking)));
    }

    // ─── Mappers ──────────────────────────────────────────────────────────────

    private DeliveryAgentResponse mapAgent(DeliveryAgent agent) {
        return DeliveryAgentResponse.builder()
                .id(agent.getId())
                .accountId(agent.getAccountId())
                .fullName(agent.getFullName())
                .phone(agent.getPhone())
                .profilePictureUrl(agent.getProfilePictureUrl())
                .vehicleNumber(agent.getVehicleNumber())
                .vehicleType(agent.getVehicleType())
                .status(agent.getStatus())
                .currentLatitude(agent.getCurrentLatitude())
                .currentLongitude(agent.getCurrentLongitude())
                .locationUpdatedAt(agent.getLocationUpdatedAt())
                .rating(agent.getRating())
                .totalDeliveries(agent.getTotalDeliveries())
                .isVerified(agent.getIsVerified())
                .createdAt(agent.getCreatedAt())
                .build();
    }

    private TrackingResponse mapTracking(DeliveryTracking t) {
        List<com.delulufoods.delivery.dto.response.TrackingEventResponse> events =
                t.getEvents().stream()
                        .map(e -> com.delulufoods.delivery.dto.response.TrackingEventResponse.builder()
                                .id(e.getId())
                                .status(e.getStatus())
                                .description(e.getDescription())
                                .occurredAt(e.getOccurredAt())
                                .build())
                        .collect(Collectors.toList());

        return TrackingResponse.builder()
                .id(t.getId())
                .orderId(t.getOrderId())
                .orderNumber(t.getOrderNumber())
                .agentId(t.getAgentId())
                .agentName(t.getAgentName())
                .agentPhone(t.getAgentPhone())
                .trackingStatus(t.getTrackingStatus())
                .riderLatitude(t.getRiderLatitude())
                .riderLongitude(t.getRiderLongitude())
                .locationUpdatedAt(t.getLocationUpdatedAt())
                .destinationLatitude(t.getDestinationLatitude())
                .destinationLongitude(t.getDestinationLongitude())
                .destinationAddress(t.getDestinationAddress())
                .estimatedArrival(t.getEstimatedArrival())
                .actualDeliveredAt(t.getActualDeliveredAt())
                .events(events)
                .createdAt(t.getCreatedAt())
                .build();
    }
}
