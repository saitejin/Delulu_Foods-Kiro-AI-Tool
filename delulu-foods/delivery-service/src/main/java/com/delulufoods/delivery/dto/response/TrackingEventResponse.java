package com.delulufoods.delivery.dto.response;

import com.delulufoods.delivery.entity.DeliveryTracking;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class TrackingEventResponse {
    private Long id;
    private DeliveryTracking.TrackingStatus status;
    private String description;
    private LocalDateTime occurredAt;
}
