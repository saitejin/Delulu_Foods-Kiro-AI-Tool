package com.delulufoods.delivery.service;

import com.delulufoods.delivery.entity.DeliveryAgent;
import com.delulufoods.delivery.entity.DeliveryTracking;
import com.delulufoods.delivery.entity.TrackingEvent;
import com.delulufoods.delivery.repository.DeliveryAgentRepository;
import com.delulufoods.delivery.repository.DeliveryTrackingRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class DeliveryService {

    private final DeliveryAgentRepository agentRepo;
    private final DeliveryTrackingRepository trackingRepo;

    // ─── Agent Registration ───────────────────────────────────────────────────

    public DeliveryAgent registerAgent(Long accountId, String fullName, String phone,
                                        String vehicleNumber, DeliveryAgent.VehicleType vehicleType) {
        if (agentRepo.existsByAccountId(accountId)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                "Delivery agent profile already exists.");
        }
        DeliveryAgent agent = DeliveryAgent.builder()
                .accountId(accountId)
                .fullName(fullName)
                .phone(phone)
                .vehicleNumber(vehicleNumber)
                .vehicleType(vehicleType)
                .status(DeliveryAgent.AgentStatus.OFFLINE)
                .build();
        return agentRepo.save(agent);
    }

    // ─── Go Online / Offline ──────────────────────────────────────────────────

    public DeliveryAgent updateAgentStatus(Long accountId, DeliveryAgent.AgentStatus status) {
        DeliveryAgent agent = getAgentByAccountId(accountId);
        agent.setStatus(status);
        log.info("Agent {} is now {}", agent.getFullName(), status);
        return agentRepo.save(agent);
    }

    // ─── Update Location ──────────────────────────────────────────────────────

    public void updateLocation(Long accountId, Double lat, Double lng) {
        DeliveryAgent agent = getAgentByAccountId(accountId);
        agent.setCurrentLatitude(lat);
        agent.setCurrentLongitude(lng);
        agent.setLocationUpdatedAt(LocalDateTime.now());
        agentRepo.save(agent);

        // Also update the tracking record if agent is on a delivery
        trackingRepo.findByAgentId(agent.getId()).stream()
                .filter(t -> t.getTrackingStatus() == DeliveryTracking.TrackingStatus.OUT_FOR_DELIVERY
                          || t.getTrackingStatus() == DeliveryTracking.TrackingStatus.ORDER_PICKED_UP)
                .forEach(t -> {
                    t.setRiderLatitude(lat);
                    t.setRiderLongitude(lng);
                    t.setLocationUpdatedAt(LocalDateTime.now());
                    trackingRepo.save(t);
                });
    }

    // ─── Create Tracking for Order ────────────────────────────────────────────

    public DeliveryTracking createTracking(Long orderId, String orderNumber,
                                           Double destLat, Double destLng, String destAddress) {
        if (trackingRepo.findByOrderId(orderId).isPresent()) {
            return trackingRepo.findByOrderId(orderId).get();
        }

        DeliveryTracking tracking = DeliveryTracking.builder()
                .orderId(orderId)
                .orderNumber(orderNumber)
                .trackingStatus(DeliveryTracking.TrackingStatus.ORDER_PLACED)
                .destinationLatitude(destLat)
                .destinationLongitude(destLng)
                .destinationAddress(destAddress)
                .build();

        addEvent(tracking, DeliveryTracking.TrackingStatus.ORDER_PLACED,
                "Your order has been placed successfully!");
        return trackingRepo.save(tracking);
    }

    // ─── Update Tracking Status ───────────────────────────────────────────────

    public DeliveryTracking updateTrackingStatus(Long orderId,
                                                  DeliveryTracking.TrackingStatus newStatus,
                                                  String agentName) {
        DeliveryTracking tracking = trackingRepo.findByOrderId(orderId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Tracking not found for order: " + orderId));

        tracking.setTrackingStatus(newStatus);

        String description = buildStatusDescription(newStatus, agentName);
        addEvent(tracking, newStatus, description);

        if (newStatus == DeliveryTracking.TrackingStatus.DELIVERED) {
            tracking.setActualDeliveredAt(LocalDateTime.now());
        }

        return trackingRepo.save(tracking);
    }

    // ─── Get Tracking Info ────────────────────────────────────────────────────

    @Transactional(readOnly = true)
    public DeliveryTracking getTrackingByOrder(Long orderId) {
        return trackingRepo.findByOrderId(orderId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Tracking information not found."));
    }

    // ─── Get Available Agents ─────────────────────────────────────────────────

    @Transactional(readOnly = true)
    public List<DeliveryAgent> getAvailableAgents() {
        return agentRepo.findByStatus(DeliveryAgent.AgentStatus.ONLINE);
    }

    // ─── Get Agent Profile by Account ID ─────────────────────────────────────

    @Transactional(readOnly = true)
    public DeliveryAgent getAgentProfile(Long accountId) {
        return getAgentByAccountId(accountId);
    }

    // ─── Private Helpers ──────────────────────────────────────────────────────

    private DeliveryAgent getAgentByAccountId(Long accountId) {
        return agentRepo.findByAccountId(accountId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Delivery agent profile not found."));
    }

    private void addEvent(DeliveryTracking tracking,
                          DeliveryTracking.TrackingStatus status, String description) {
        TrackingEvent event = TrackingEvent.builder()
                .tracking(tracking)
                .status(status)
                .description(description)
                .build();
        tracking.getEvents().add(event);
    }

    private String buildStatusDescription(DeliveryTracking.TrackingStatus status, String agentName) {
        return switch (status) {
            case ORDER_CONFIRMED      -> "Restaurant has confirmed your order!";
            case PREPARING            -> "The chef is preparing your food now.";
            case READY_FOR_PICKUP     -> "Your order is ready and waiting for a rider.";
            case RIDER_ASSIGNED       -> (agentName != null ? agentName : "A rider") + " has been assigned to your order.";
            case ORDER_PICKED_UP      -> (agentName != null ? agentName : "Rider") + " has picked up your order!";
            case OUT_FOR_DELIVERY     -> "Your order is on its way!";
            case ARRIVING_SOON        -> "Almost there! Your order is about to arrive.";
            case DELIVERED            -> "Order delivered! Enjoy your meal.";
            default                   -> "Order status updated.";
        };
    }
}
