package com.tradeflow.oms.execution;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ExecutionRepository extends JpaRepository<Execution, Long> {
    List<Execution> findByOrderId(Long orderId);
    List<Execution> findTop10ByOrderByExecTimeDesc();

    @Query("SELECT COALESCE(SUM(e.executedQty), 0) FROM Execution e WHERE e.execTime >= :startOfDay")
    long getDailyShareVolume(@Param("startOfDay") LocalDateTime startOfDay);

    @Query("SELECT COALESCE(SUM(e.executedQty * e.execPrice), 0) FROM Execution e WHERE e.execTime >= :startOfDay")
    BigDecimal getDailyValueVolume(@Param("startOfDay") LocalDateTime startOfDay);
}
