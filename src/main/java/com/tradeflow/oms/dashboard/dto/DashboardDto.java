package com.tradeflow.oms.dashboard.dto;

import com.tradeflow.oms.execution.dto.ExecutionResponse;
import com.tradeflow.oms.fix.FixSessionEntity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DashboardDto {
    private List<FixSessionEntity> connectedSessions;
    private long totalOrdersSent;
    private long ordersFilled;
    private long ordersCancelled;
    private long ordersPending;
    private long ordersRejected;
    private BigDecimal dailyValueVolume;
    private long dailyShareVolume;
    private List<ExecutionResponse> recentExecutions;
}
