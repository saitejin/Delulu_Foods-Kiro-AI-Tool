package com.delulufoods.notification.repository;

import com.delulufoods.notification.entity.EmailLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EmailLogRepository extends JpaRepository<EmailLog, Long> {

    List<EmailLog> findByStatusAndRetryCountLessThan(EmailLog.EmailStatus status, int maxRetries);

    List<EmailLog> findByRecipientEmailOrderBySentAtDesc(String email);
}
