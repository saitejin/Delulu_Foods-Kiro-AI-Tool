package com.delulufoods.notification.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

/**
 * Audit log of every email sent by the platform.
 * Useful for debugging and preventing duplicate sends.
 */
@Entity
@Table(name = "email_logs",
    indexes = {
        @Index(name = "idx_recipient_email", columnList = "recipientEmail"),
        @Index(name = "idx_status", columnList = "status")
    }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EmailLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String recipientEmail;

    @Column(nullable = false, length = 200)
    private String subject;

    @Column(nullable = false, length = 30)
    private String templateName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    @Builder.Default
    private EmailStatus status = EmailStatus.PENDING;

    @Column(length = 500)
    private String failureReason;

    private Integer retryCount = 0;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime sentAt;

    public enum EmailStatus {
        PENDING, SENT, FAILED
    }
}
