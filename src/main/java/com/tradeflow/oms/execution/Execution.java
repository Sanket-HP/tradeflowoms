package com.tradeflow.oms.execution;

import com.tradeflow.oms.order.Order;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "executions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Execution {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "exec_id", length = 100, unique = true, nullable = false)
    private String execId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;

    @Column(name = "executed_qty", nullable = false)
    private Integer executedQty;

    @Column(name = "remaining_qty", nullable = false)
    private Integer remainingQty;

    @Column(name = "exec_price", nullable = false, precision = 18, scale = 4)
    private BigDecimal execPrice;

    @Column(name = "exec_status", length = 20, nullable = false)
    private String execStatus;

    @Builder.Default
    @Column(name = "exec_time", nullable = false)
    private LocalDateTime execTime = LocalDateTime.now();

    @PrePersist
    protected void onCreate() {
        this.execTime = LocalDateTime.now();
    }
}
