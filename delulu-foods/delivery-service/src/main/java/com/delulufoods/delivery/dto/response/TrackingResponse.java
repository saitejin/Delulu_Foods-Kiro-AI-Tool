package com.delulufoods.delivery.dto.response;

import com.delulufoods.delivery.entity.DeliveryTracking;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public class TrackingResponse {
    private Long id;
    private Long orderId;
    private String orderNumber;
    private Long agentId;
    private String agentName;
    private String agentPhone;
    private DeliveryTracking.TrackingStatus trackingStatus;
    private Double riderLatitude;
    private Double riderLongitude;
    private LocalDateTime locationUpdatedAt;
    private Double destinationLatitude;
    private Double destinationLongitude;
    private String destinationAddress;
    private LocalDateTime estimatedArrival;
    private LocalDateTime actualDeliveredAt;
    private List<TrackingEventResponse> events;
    private LocalDateTime createdAt;
}
