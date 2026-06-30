package com.delulufoods.notification.service;

import com.delulufoods.notification.entity.EmailLog;
import com.delulufoods.notification.repository.EmailLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * Email service — currently logs email attempts to DB.
 * Wire up JavaMailSender + real SMTP credentials to enable actual sending.
 */
@Service
@RequiredArgsConstructor
public class EmailService {

    private final EmailLogRepository emailLogRepository;

    @Value("${delulu.notification.from-email}")
    private String fromEmail;

    @Value("${delulu.notification.from-name}")
    private String fromName;

    private static final org.slf4j.Logger log =
            org.slf4j.LoggerFactory.getLogger(EmailService.class);

    /**
     * Logs the email attempt. Replace body with real SMTP sending
     * once you configure mail credentials in application.yml.
     */
    @Async("emailTaskExecutor")
    public void sendTemplateEmail(String to, String subject,
                                   String templateName, Map<String, Object> templateVariables) {
        EmailLog emailLog = EmailLog.builder()
                .recipientEmail(to)
                .subject(subject)
                .templateName(templateName)
                .status(EmailLog.EmailStatus.SENT)   // Mark SENT for now (no SMTP)
                .build();
        emailLogRepository.save(emailLog);
        log.info("Email logged (SMTP not configured): to={}, subject={}", to, subject);
    }

    @Async("emailTaskExecutor")
    public void sendOrderConfirmation(String to, String customerName,
                                       String orderNumber, Double finalAmount) {
        sendTemplateEmail(to,
                "Your Delulu Foods order is confirmed! #" + orderNumber,
                "order-confirmation",
                Map.of("customerName", customerName,
                       "orderNumber",  orderNumber,
                       "finalAmount",  finalAmount));
    }

    @Async("emailTaskExecutor")
    public void sendPasswordResetEmail(String to, String resetToken) {
        String link = "https://app.delulufoods.com/reset-password?token=" + resetToken;
        sendTemplateEmail(to, "Reset your Delulu Foods password", "password-reset",
                Map.of("resetLink", link, "expiryMinutes", 60));
    }

    @Async("emailTaskExecutor")
    public void sendWelcomeEmail(String to, String firstName) {
        sendTemplateEmail(to, "Welcome to Delulu Foods!", "welcome",
                Map.of("firstName", firstName));
    }
}
