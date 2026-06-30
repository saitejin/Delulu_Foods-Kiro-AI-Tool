package com.delulufoods.user.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class AddressRequest {

    @NotBlank(message = "Address label is required (e.g., Home, Work)")
    private String addressLabel;

    @NotBlank(message = "Address line 1 is required")
    private String addressLine1;

    private String addressLine2;

    @NotBlank(message = "City is required")
    private String city;

    @NotBlank(message = "State is required")
    private String state;

    @NotBlank(message = "Pincode is required")
    @Pattern(regexp = "^[1-9][0-9]{5}$", message = "Please enter a valid 6-digit pincode")
    private String pincode;

    private String landmark;

    private Double latitude;
    private Double longitude;

    private Boolean isDefault = false;
}
