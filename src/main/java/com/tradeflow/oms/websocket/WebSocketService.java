package com.tradeflow.oms.websocket;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class WebSocketService {

    private final SimpMessagingTemplate messagingTemplate;

    public void sendOrderUpdate(Object orderPayload) {
        log.info("Broadcasting order update via WebSocket: {}", orderPayload);
        messagingTemplate.convertAndSend("/topic/orders", orderPayload);
    }

    public void sendDashboardUpdate(Object dashboardPayload) {
        log.info("Broadcasting dashboard stats update via WebSocket");
        messagingTemplate.convertAndSend("/topic/dashboard", dashboardPayload);
    }
}
