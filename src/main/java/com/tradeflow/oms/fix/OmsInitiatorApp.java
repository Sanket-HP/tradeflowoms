package com.tradeflow.oms.fix;

import com.tradeflow.oms.execution.Execution;
import com.tradeflow.oms.execution.ExecutionRepository;
import com.tradeflow.oms.order.*;
import com.tradeflow.oms.websocket.WebSocketService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import quickfix.*;
import quickfix.fix44.ExecutionReport;
import quickfix.fix44.Reject;

import java.time.LocalDateTime;

@Component
@Slf4j
public class OmsInitiatorApp extends MessageCracker implements Application {

    private final OrderRepository orderRepository;
    private final ExecutionRepository executionRepository;
    private final FixSessionRepository fixSessionRepository;
    private final WebSocketService webSocketService;

    public OmsInitiatorApp(OrderRepository orderRepository,
                           ExecutionRepository executionRepository,
                           FixSessionRepository fixSessionRepository,
                           WebSocketService webSocketService) {
        this.orderRepository = orderRepository;
        this.executionRepository = executionRepository;
        this.fixSessionRepository = fixSessionRepository;
        this.webSocketService = webSocketService;
    }

    @Override
    public void onCreate(SessionID sessionId) {
        log.info("Initiator session created: {}", sessionId);
        updateSessionStatus(sessionId.toString(), "CREATED");
    }

    @Override
    public void onLogon(SessionID sessionId) {
        log.info("Initiator session logon: {}", sessionId);
        updateSessionStatus(sessionId.toString(), "CONNECTED");
    }

    @Override
    public void onLogout(SessionID sessionId) {
        log.info("Initiator session logout: {}", sessionId);
        updateSessionStatus(sessionId.toString(), "DISCONNECTED");
    }

    @Override
    public void toAdmin(Message message, SessionID sessionId) {
        // Log or inspect administrative messages sent to exchange
    }

    @Override
    public void fromAdmin(Message message, SessionID sessionId) 
            throws FieldNotFound, IncorrectDataFormat, IncorrectTagValue, RejectLogon {
        // Log or inspect administrative messages received from exchange
    }

    @Override
    public void toApp(Message message, SessionID sessionId) throws DoNotSend {
        log.info("Initiator sending application message: {}", message);
    }

    @Override
    public void fromApp(Message message, SessionID sessionId) 
            throws FieldNotFound, IncorrectDataFormat, IncorrectTagValue, UnsupportedMessageType {
        log.info("Initiator received application message: {}", message);
        try {
            crack(message, sessionId);
        } catch (UnsupportedMessageType ex) {
            log.warn("Unsupported message type received: {}", ex.getMessage());
        }
    }

    // This method is called by crack() when an ExecutionReport is received
    public void onMessage(ExecutionReport report, SessionID sessionId) throws FieldNotFound, IncorrectTagValue {
        log.info("Processing ExecutionReport from session: {}", sessionId);
        FixMessageParser.ParsedExecutionReport parsed = FixMessageParser.parseExecutionReport(report);

        String lookupClOrdId = (parsed.getOrigClOrdId() != null && !parsed.getOrigClOrdId().isEmpty())
                ? parsed.getOrigClOrdId()
                : parsed.getClOrdId();

        Order order = orderRepository.findByClOrdId(lookupClOrdId)
                .orElse(null);

        if (order == null) {
            log.error("Received execution report for unknown clOrdId: {} (lookupClOrdId: {})", parsed.getClOrdId(), lookupClOrdId);
            return;
        }

        OrderStatus newStatus = mapFixStatusToInternal(parsed.getOrdStatus());
        order.setStatus(newStatus);
        orderRepository.save(order);

        Execution exec = Execution.builder()
                .execId(parsed.getExecId())
                .order(order)
                .executedQty(parsed.getCumQty())
                .remainingQty(parsed.getLeavesQty())
                .execPrice(parsed.getAveragePrice())
                .execStatus(String.valueOf(parsed.getOrdStatus()))
                .build();
        executionRepository.save(exec);

        webSocketService.sendOrderUpdate(com.tradeflow.oms.order.dto.OrderResponse.builder()
                .id(order.getId())
                .clOrdId(order.getClOrdId())
                .traderName(order.getTraderName())
                .symbol(order.getSymbol())
                .side(order.getSide())
                .quantity(order.getQuantity())
                .price(order.getPrice())
                .orderType(order.getOrderType())
                .status(order.getStatus())
                .createdAt(order.getCreatedAt())
                .updatedAt(order.getUpdatedAt())
                .build());
    }

    // This method is called by crack() when a Reject is received
    public void onMessage(Reject reject, SessionID sessionId) throws FieldNotFound {
        log.warn("Processing Reject message from session: {}", sessionId);
        FixMessageParser.ParsedReject parsed = FixMessageParser.parseReject(reject);
        log.error("FIX message rejected by exchange. RefSeqNum: {}, RefTagId: {}, Reason: {}",
                parsed.getRefSeqNum(), parsed.getRefTagId(), parsed.getText());
    }

    private void updateSessionStatus(String sessionId, String status) {
        try {
            FixSessionEntity session = fixSessionRepository.findBySessionId(sessionId)
                    .orElse(FixSessionEntity.builder()
                            .sessionId(sessionId)
                            .role("INITIATOR")
                            .build());
            session.setStatus(status);
            session.setLastConnected(LocalDateTime.now());
            fixSessionRepository.save(session);
        } catch (Exception ex) {
            log.error("Failed to update FIX session status in DB", ex);
        }
    }

    private OrderStatus mapFixStatusToInternal(char ordStatus) {
        return switch (ordStatus) {
            case quickfix.field.OrdStatus.NEW -> OrderStatus.NEW;
            case quickfix.field.OrdStatus.PARTIALLY_FILLED -> OrderStatus.PARTIALLY_FILLED;
            case quickfix.field.OrdStatus.FILLED -> OrderStatus.FILLED;
            case quickfix.field.OrdStatus.CANCELED -> OrderStatus.CANCELED;
            case quickfix.field.OrdStatus.REJECTED -> OrderStatus.REJECTED;
            case quickfix.field.OrdStatus.PENDING_CANCEL -> OrderStatus.PENDING_CANCEL;
            default -> OrderStatus.PENDING_NEW;
        };
    }
}
