package com.tradeflow.oms.order;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@ActiveProfiles("test")
public class OrderRepositoryTest {

    @Autowired
    private OrderRepository orderRepository;

    private Order buyOrder;
    private Order sellOrder;

    @BeforeEach
    public void setUp() {
        orderRepository.deleteAll();

        buyOrder = Order.builder()
                .clOrdId("CLORD-BUY-100")
                .traderName("traderAlice")
                .symbol("AAPL")
                .side(OrderSide.BUY)
                .quantity(100)
                .price(BigDecimal.valueOf(150.00))
                .orderType(OrderType.LIMIT)
                .status(OrderStatus.NEW)
                .build();

        sellOrder = Order.builder()
                .clOrdId("CLORD-SELL-200")
                .traderName("traderBob")
                .symbol("MSFT")
                .side(OrderSide.SELL)
                .quantity(200)
                .price(BigDecimal.valueOf(350.00))
                .orderType(OrderType.LIMIT)
                .status(OrderStatus.FILLED)
                .build();

        orderRepository.save(buyOrder);
        orderRepository.save(sellOrder);
    }

    @Test
    public void testFindByClOrdIdSuccess() {
        Optional<Order> found = orderRepository.findByClOrdId("CLORD-BUY-100");
        assertTrue(found.isPresent());
        assertEquals("AAPL", found.get().getSymbol());
        assertEquals("traderAlice", found.get().getTraderName());
    }

    @Test
    public void testFindByClOrdIdNotFound() {
        Optional<Order> found = orderRepository.findByClOrdId("NONEXISTENT");
        assertFalse(found.isPresent());
    }

    @Test
    public void testSearchOrdersBySymbol() {
        List<Order> results = orderRepository.searchOrders("aapl", null, null, null);
        assertEquals(1, results.size());
        assertEquals("CLORD-BUY-100", results.get(0).getClOrdId());
    }

    @Test
    public void testSearchOrdersBySide() {
        List<Order> results = orderRepository.searchOrders(null, OrderSide.SELL, null, null);
        assertEquals(1, results.size());
        assertEquals("CLORD-SELL-200", results.get(0).getClOrdId());
    }

    @Test
    public void testSearchOrdersByStatus() {
        List<Order> results = orderRepository.searchOrders(null, null, OrderStatus.FILLED, null);
        assertEquals(1, results.size());
        assertEquals("CLORD-SELL-200", results.get(0).getClOrdId());
    }

    @Test
    public void testSearchOrdersByTraderName() {
        List<Order> results = orderRepository.searchOrders(null, null, null, "bob");
        assertEquals(1, results.size());
        assertEquals("CLORD-SELL-200", results.get(0).getClOrdId());
    }

    @Test
    public void testSearchOrdersAllMatch() {
        List<Order> results = orderRepository.searchOrders("MSFT", OrderSide.SELL, OrderStatus.FILLED, "Bob");
        assertEquals(1, results.size());
        assertEquals("CLORD-SELL-200", results.get(0).getClOrdId());
    }

    @Test
    public void testSearchOrdersNoMatch() {
        List<Order> results = orderRepository.searchOrders("AAPL", OrderSide.SELL, null, null);
        assertTrue(results.isEmpty());
    }
}
