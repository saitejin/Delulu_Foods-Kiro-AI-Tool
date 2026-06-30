package com.delulufoods.delivery.repository;

import com.delulufoods.delivery.entity.DeliveryAgent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DeliveryAgentRepository extends JpaRepository<DeliveryAgent, Long> {
    Optional<DeliveryAgent> findByAccountId(Long accountId);
    List<DeliveryAgent> findByStatus(DeliveryAgent.AgentStatus status);
    boolean existsByAccountId(Long accountId);
}
