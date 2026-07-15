package com.tradeflow.oms.dashboard;

import com.tradeflow.oms.dashboard.dto.DashboardDto;
import com.tradeflow.oms.execution.ExecutionRepository;
import com.tradeflow.oms.execution.dto.ExecutionMapper;
import com.tradeflow.oms.fix.FixSessionRepository;
import com.tradeflow.oms.order.OrderRepository;
import com.tradeflow.oms.order.OrderStatus;
import com.tradeflow.oms.websocket.WebSocketService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class DashboardService {

    private final OrderRepository orderRepository;
    private final ExecutionRepository executionRepository;
    private final FixSessionRepository fixSessionRepository;
    private final ExecutionMapper executionMapper;
    private final WebSocketService webSocketService;

    @Transactional(readOnly = true)
    public DashboardDto getDashboardData() {
        LocalDateTime startOfDay = LocalDateTime.now().with(LocalTime.MIN);

        var sessions = fixSessionRepository.findAll();

        long totalSent = orderRepository.count();
        
        // Filter in-memory for simpler code and to avoid database dialect count overheads on small datasets
        var allOrders = orderRepository.findAll();
        long filled = allOrders.stream().filter(o -> o.getStatus() == OrderStatus.FILLED).count();
        long cancelled = allOrders.stream().filter(o -> o.getStatus() == OrderStatus.CANCELED).count();
        long rejected = allOrders.stream().filter(o -> o.getStatus() == OrderStatus.REJECTED).count();
        long pending = allOrders.stream()
                .filter(o -> o.getStatus() == OrderStatus.PENDING_NEW || 
                             o.getStatus() == OrderStatus.NEW || 
                             o.getStatus() == OrderStatus.PENDING_CANCEL || 
                             o.getStatus() == OrderStatus.PARTIALLY_FILLED)
                .count();

        long dailyShareVolume = executionRepository.getDailyShareVolume(startOfDay);
        BigDecimal dailyValueVolume = executionRepository.getDailyValueVolume(startOfDay);

        var recentExecutions = executionRepository.findTop10ByOrderByExecTimeDesc().stream()
                .map(executionMapper::toResponse)
                .collect(Collectors.toList());

        return DashboardDto.builder()
                .connectedSessions(sessions)
                .totalOrdersSent(totalSent)
                .ordersFilled(filled)
                .ordersCancelled(cancelled)
                .ordersRejected(rejected)
                .ordersPending(pending)
                .dailyShareVolume(dailyShareVolume)
                .dailyValueVolume(dailyValueVolume)
                .recentExecutions(recentExecutions)
                .build();
    }

    @Scheduled(fixedDelay = 5000)
    public void broadcastDashboardStats() {
        try {
            DashboardDto stats = getDashboardData();
            webSocketService.sendDashboardUpdate(stats);
        } catch (Exception ex) {
            log.error("Failed to broadcast dashboard statistics updates", ex);
        }
    }
}
