package com.tradeflow.oms.fix;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import quickfix.*;
import quickfix.field.*;
import quickfix.fix44.NewOrderSingle;
import quickfix.fix44.OrderCancelRequest;

import java.time.LocalDateTime;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Component
@Slf4j
public class ExchangeAcceptorApp extends MessageCracker implements Application {

    private final FixSessionRepository fixSessionRepository;
    private final ExecutorService executorService = Executors.newCachedThreadPool();

    public ExchangeAcceptorApp(FixSessionRepository fixSessionRepository) {
        this.fixSessionRepository = fixSessionRepository;
    }

    @Override
    public void onCreate(SessionID sessionId) {
        log.info("Acceptor session created: {}", sessionId);
        updateSessionStatus(sessionId.toString(), "CREATED");
    }

    @Override
    public void onLogon(SessionID sessionId) {
        log.info("Acceptor session logon: {}", sessionId);
        updateSessionStatus(sessionId.toString(), "CONNECTED");
    }

    @Override
    public void onLogout(SessionID sessionId) {
        log.info("Acceptor session logout: {}", sessionId);
        updateSessionStatus(sessionId.toString(), "DISCONNECTED");
    }

    @Override
    public void toAdmin(Message message, SessionID sessionId) {
        // Log administrative messages sent to client
    }

    @Override
    public void fromAdmin(Message message, SessionID sessionId) 
            throws FieldNotFound, IncorrectDataFormat, IncorrectTagValue, RejectLogon {
        // Log administrative messages received from client
    }

    @Override
    public void toApp(Message message, SessionID sessionId) throws DoNotSend {
        log.info("Acceptor sending application message: {}", message);
    }

    @Override
    public void fromApp(Message message, SessionID sessionId) 
            throws FieldNotFound, IncorrectDataFormat, IncorrectTagValue, UnsupportedMessageType {
        log.info("Acceptor received application message: {}", message);
        try {
            crack(message, sessionId);
        } catch (UnsupportedMessageType ex) {
            log.warn("Unsupported message type received by Acceptor: {}", ex.getMessage());
        }
    }

    public void onMessage(NewOrderSingle order, SessionID sessionId) 
            throws FieldNotFound, UnsupportedMessageType, IncorrectTagValue {
        log.info("Exchange simulator processing NewOrderSingle: {}", order);

        String clOrdId = order.getClOrdID().getValue();
        String symbol = order.getSymbol().getValue();
        char side = order.getSide().getValue();
        int qty = (int) order.getOrderQty().getValue();
        double price = order.isSetPrice() ? order.getPrice().getValue() : 100.0;

        if ("REJ".equalsIgnoreCase(symbol) || qty > 1000000) {
            String execId = "EXEC-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
            String exchangeOrderId = "ORD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
            Message rejectReport = FixMessageBuilder.buildExecutionReport(
                    exchangeOrderId, clOrdId, null, execId,
                    ExecType.REJECTED, OrdStatus.REJECTED, side, price, qty, 0, qty, symbol
            );
            send(rejectReport, sessionId);
            return;
        }

        executorService.submit(() -> {
            try {
                String exchangeOrderId = "ORD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
                
                // 1. Send NEW execution report
                String execIdNew = "EXEC-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
                Message newReport = FixMessageBuilder.buildExecutionReport(
                        exchangeOrderId, clOrdId, null, execIdNew,
                        ExecType.NEW, OrdStatus.NEW, side, price, qty, 0, qty, symbol
                );
                send(newReport, sessionId);

                // Simulate matching latency of 500ms
                Thread.sleep(500);

                // 2. Send FILLED execution report
                String execIdFill = "EXEC-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
                Message filledReport = FixMessageBuilder.buildExecutionReport(
                        exchangeOrderId, clOrdId, null, execIdFill,
                        ExecType.TRADE, OrdStatus.FILLED, side, price, qty, qty, 0, symbol
                );
                send(filledReport, sessionId);

            } catch (Exception ex) {
                log.error("Error simulating order execution", ex);
            }
        });
    }

    public void onMessage(OrderCancelRequest cancelRequest, SessionID sessionId) 
            throws FieldNotFound, UnsupportedMessageType, IncorrectTagValue {
        log.info("Exchange simulator processing OrderCancelRequest: {}", cancelRequest);

        String clOrdId = cancelRequest.getClOrdID().getValue();
        String origClOrdId = cancelRequest.getOrigClOrdID().getValue();
        String symbol = cancelRequest.getSymbol().getValue();
        char side = cancelRequest.getSide().getValue();
        int qty = (int) cancelRequest.getOrderQty().getValue();

        executorService.submit(() -> {
            try {
                // Simulate cancel latency
                Thread.sleep(200);

                String exchangeOrderId = "ORD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
                String execId = "EXEC-C-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
                
                // Send CANCELED execution report
                Message cancelReport = FixMessageBuilder.buildExecutionReport(
                        exchangeOrderId, clOrdId, origClOrdId, execId,
                        ExecType.CANCELED, OrdStatus.CANCELED, side, 0.0, qty, 0, 0, symbol
                );
                send(cancelReport, sessionId);

            } catch (Exception ex) {
                log.error("Error processing order cancel", ex);
            }
        });
    }

    private void send(Message message, SessionID sessionId) {
        try {
            Session.sendToTarget(message, sessionId);
        } catch (SessionNotFound e) {
            log.error("Session not found: {}", sessionId, e);
        }
    }

    private void updateSessionStatus(String sessionId, String status) {
        try {
            FixSessionEntity session = fixSessionRepository.findBySessionId(sessionId)
                    .orElse(FixSessionEntity.builder()
                            .sessionId(sessionId)
                            .role("ACCEPTOR")
                            .build());
            session.setStatus(status);
            session.setLastConnected(LocalDateTime.now());
            fixSessionRepository.save(session);
        } catch (Exception ex) {
            log.error("Failed to update Acceptor session status in DB", ex);
        }
    }
}
