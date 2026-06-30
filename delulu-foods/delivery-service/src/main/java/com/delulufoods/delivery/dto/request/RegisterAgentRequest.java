package com.delulufoods.delivery.dto.request;

import com.delulufoods.delivery.entity.DeliveryAgent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class RegisterAgentRequest {

    @NotBlank(message = "Full name is required")
    private String fullName;

    @NotBlank(message = "Phone number is required")
    @Pattern(regexp = "^[6-9]\\d{9}$", message = "Enter a valid 10-digit mobile number")
    private String phone;

    private String vehicleNumber;

    @NotNull(message = "Vehicle type is required")
    private DeliveryAgent.VehicleType vehicleType;
}
