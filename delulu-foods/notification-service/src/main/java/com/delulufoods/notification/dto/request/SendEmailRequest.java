package com.delulufoods.notification.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.Map;

@Data
public class SendEmailRequest {

    @NotBlank(message = "Recipient email is required")
    @Email(message = "Enter a valid email address")
    private String recipientEmail;

    @NotBlank(message = "Subject is required")
    private String subject;

    @NotBlank(message = "Template name is required")
    private String templateName;

    // Variables injected into the Thymeleaf template
    private Map<String, Object> templateVariables;
}
