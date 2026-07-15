package com.tradeflow.oms.execution.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ExecutionResponse {
    private Long id;
    private String execId;
    private Long orderId;
    private Integer executedQty;
    private Integer remainingQty;
    private BigDecimal execPrice;
    private String execStatus;
    private LocalDateTime execTime;
}
