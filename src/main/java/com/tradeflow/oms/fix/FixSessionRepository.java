package com.tradeflow.oms.fix;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface FixSessionRepository extends JpaRepository<FixSessionEntity, Long> {
    Optional<FixSessionEntity> findBySessionId(String sessionId);
}
