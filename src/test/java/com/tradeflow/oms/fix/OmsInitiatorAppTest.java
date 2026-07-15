package com.tradeflow.oms.fix;

import com.tradeflow.oms.execution.Execution;
import com.tradeflow.oms.execution.ExecutionRepository;
import com.tradeflow.oms.order.*;
import com.tradeflow.oms.websocket.WebSocketService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import quickfix.SessionID;
import quickfix.field.ExecType;
import quickfix.field.OrdStatus;
import quickfix.field.Side;
import quickfix.fix44.ExecutionReport;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class OmsInitiatorAppTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private ExecutionRepository executionRepository;

    @Mock
    private FixSessionRepository fixSessionRepository;

    @Mock
    private WebSocketService webSocketService;

    private OmsInitiatorApp omsInitiatorApp;
    private SessionID sessionId;

    @BeforeEach
    public void setUp() {
        omsInitiatorApp = new OmsInitiatorApp(
                orderRepository,
                executionRepository,
                fixSessionRepository,
                webSocketService
        );
        sessionId = new SessionID("FIX.4.4", "OMS_INITIATOR", "EXCHANGE_SIMULATOR");
    }

    @Test
    public void testOnExecutionReportNewOrder() throws Exception {
        // Given
        Order order = Order.builder()
                .id(1L)
                .clOrdId("CLORD-123")
                .traderName("trader")
                .symbol("AAPL")
                .side(OrderSide.BUY)
                .quantity(100)
                .price(BigDecimal.valueOf(150.0))
                .status(OrderStatus.PENDING_NEW)
                .build();

        ExecutionReport report = FixMessageBuilder.buildExecutionReport(
                "ORD-999", "CLORD-123", null, "EXEC-001",
                ExecType.NEW, OrdStatus.NEW, Side.BUY, 150.0, 100, 0, 100, "AAPL"
        );

        when(orderRepository.findByClOrdId("CLORD-123")).thenReturn(Optional.of(order));

        // When
        omsInitiatorApp.onMessage(report, sessionId);

        // Then
        assertEquals(OrderStatus.NEW, order.getStatus());
        verify(orderRepository, times(1)).save(order);

        ArgumentCaptor<Execution> execCaptor = ArgumentCaptor.forClass(Execution.class);
        verify(executionRepository, times(1)).save(execCaptor.capture());
        Execution savedExec = execCaptor.getValue();
        assertEquals("EXEC-001", savedExec.getExecId());
        assertEquals(order, savedExec.getOrder());
        assertEquals(0, savedExec.getExecutedQty());
        assertEquals(100, savedExec.getRemainingQty());
        assertEquals(BigDecimal.valueOf(150.0), savedExec.getExecPrice());
        assertEquals("0", savedExec.getExecStatus()); // OrdStatus.NEW is '0'

        verify(webSocketService, times(1)).sendOrderUpdate(any());
    }

    @Test
    public void testOnExecutionReportFilledOrder() throws Exception {
        // Given
        Order order = Order.builder()
                .id(2L)
                .clOrdId("CLORD-456")
                .traderName("trader")
                .symbol("AAPL")
                .side(OrderSide.BUY)
                .quantity(100)
                .price(BigDecimal.valueOf(150.0))
                .status(OrderStatus.NEW)
                .build();

        ExecutionReport report = FixMessageBuilder.buildExecutionReport(
                "ORD-999", "CLORD-456", null, "EXEC-002",
                ExecType.TRADE, OrdStatus.FILLED, Side.BUY, 150.0, 100, 100, 0, "AAPL"
        );

        when(orderRepository.findByClOrdId("CLORD-456")).thenReturn(Optional.of(order));

        // When
        omsInitiatorApp.onMessage(report, sessionId);

        // Then
        assertEquals(OrderStatus.FILLED, order.getStatus());
        verify(orderRepository, times(1)).save(order);

        ArgumentCaptor<Execution> execCaptor = ArgumentCaptor.forClass(Execution.class);
        verify(executionRepository, times(1)).save(execCaptor.capture());
        Execution savedExec = execCaptor.getValue();
        assertEquals("EXEC-002", savedExec.getExecId());
        assertEquals(100, savedExec.getExecutedQty());
        assertEquals(0, savedExec.getRemainingQty());
        assertEquals("2", savedExec.getExecStatus()); // OrdStatus.FILLED is '2'

        verify(webSocketService, times(1)).sendOrderUpdate(any());
    }

    @Test
    public void testOnExecutionReportCanceledOrderWithOrigClOrdId() throws Exception {
        // Given
        Order order = Order.builder()
                .id(3L)
                .clOrdId("CLORD-789")
                .traderName("trader")
                .symbol("AAPL")
                .side(OrderSide.BUY)
                .quantity(100)
                .price(BigDecimal.valueOf(150.0))
                .status(OrderStatus.PENDING_CANCEL)
                .build();

        // ExecutionReport for cancel: ClOrdID is the cancel message's ID, OrigClOrdID is the original order's ID
        ExecutionReport report = FixMessageBuilder.buildExecutionReport(
                "ORD-999", "CLORD-789-C", "CLORD-789", "EXEC-003",
                ExecType.CANCELED, OrdStatus.CANCELED, Side.BUY, 0.0, 100, 0, 0, "AAPL"
        );

        when(orderRepository.findByClOrdId("CLORD-789")).thenReturn(Optional.of(order));

        // When
        omsInitiatorApp.onMessage(report, sessionId);

        // Then
        assertEquals(OrderStatus.CANCELED, order.getStatus());
        verify(orderRepository, times(1)).save(order);

        ArgumentCaptor<Execution> execCaptor = ArgumentCaptor.forClass(Execution.class);
        verify(executionRepository, times(1)).save(execCaptor.capture());
        Execution savedExec = execCaptor.getValue();
        assertEquals("EXEC-003", savedExec.getExecId());
        assertEquals("4", savedExec.getExecStatus()); // OrdStatus.CANCELED is '4'

        verify(webSocketService, times(1)).sendOrderUpdate(any());
    }
}
