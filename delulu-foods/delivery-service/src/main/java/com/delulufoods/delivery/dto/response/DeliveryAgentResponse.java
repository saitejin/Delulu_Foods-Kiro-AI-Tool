package com.delulufoods.delivery.dto.response;

import com.delulufoods.delivery.entity.DeliveryAgent;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class DeliveryAgentResponse {
    private Long id;
    private Long accountId;
    private String fullName;
    private String phone;
    private String profilePictureUrl;
    private String vehicleNumber;
    private DeliveryAgent.VehicleType vehicleType;
    private DeliveryAgent.AgentStatus status;
    private Double currentLatitude;
    private Double currentLongitude;
    private LocalDateTime locationUpdatedAt;
    private Double rating;
    private Integer totalDeliveries;
    private Boolean isVerified;
    private LocalDateTime createdAt;
}
