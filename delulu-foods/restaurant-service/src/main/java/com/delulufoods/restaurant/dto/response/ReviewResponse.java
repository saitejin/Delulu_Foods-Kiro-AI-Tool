package com.delulufoods.restaurant.dto.response;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class ReviewResponse {
    private Long id;
    private Long restaurantId;
    private Long customerId;
    private Long orderId;
    private Integer rating;
    private String reviewText;
    private Boolean isVisible;
    private LocalDateTime createdAt;
}
