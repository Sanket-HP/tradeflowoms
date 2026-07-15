package com.tradeflow.oms.order;

import com.tradeflow.oms.common.audit.AuditLogService;
import com.tradeflow.oms.order.dto.OrderMapper;
import com.tradeflow.oms.order.dto.OrderRequest;
import com.tradeflow.oms.order.dto.OrderResponse;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import quickfix.Session;
import quickfix.SessionID;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private OrderMapper orderMapper;

    @Mock
    private AuditLogService auditLogService;

    @InjectMocks
    private OrderService orderService;

    private MockedStatic<Session> sessionMockedStatic;

    @BeforeEach
    public void setUp() {
        sessionMockedStatic = mockStatic(Session.class);
    }

    @AfterEach
    public void tearDown() {
        sessionMockedStatic.close();
    }

    @Test
    public void testCreateOrderSuccess() throws Exception {
        OrderRequest request = OrderRequest.builder()
                .symbol("AAPL")
                .side(OrderSide.BUY)
                .quantity(100)
                .price(BigDecimal.valueOf(150.00))
                .orderType(OrderType.LIMIT)
                .build();

        Order order = Order.builder()
                .id(1L)
                .clOrdId("CLORD-XYZ")
                .symbol("AAPL")
                .side(OrderSide.BUY)
                .quantity(100)
                .price(BigDecimal.valueOf(150.00))
                .orderType(OrderType.LIMIT)
                .status(OrderStatus.PENDING_NEW)
                .build();

        OrderResponse expectedResponse = OrderResponse.builder()
                .id(1L)
                .clOrdId("CLORD-XYZ")
                .symbol("AAPL")
                .side(OrderSide.BUY)
                .quantity(100)
                .price(BigDecimal.valueOf(150.00))
                .status(OrderStatus.PENDING_NEW)
                .build();

        when(orderMapper.toEntity(any(OrderRequest.class))).thenReturn(order);
        when(orderRepository.save(any(Order.class))).thenReturn(order);
        when(orderMapper.toResponse(any(Order.class))).thenReturn(expectedResponse);

        sessionMockedStatic.when(() -> Session.sendToTarget(any(quickfix.Message.class), any(SessionID.class)))
                .thenReturn(true);

        OrderResponse response = orderService.createOrder(request, "trader");

        assertNotNull(response);
        assertEquals("AAPL", response.getSymbol());
        assertEquals(OrderStatus.PENDING_NEW, response.getStatus());

        verify(orderRepository, times(1)).save(any(Order.class));
        verify(auditLogService, times(1)).log(eq("trader"), eq("SUBMIT_ORDER"), anyString());
    }
}
