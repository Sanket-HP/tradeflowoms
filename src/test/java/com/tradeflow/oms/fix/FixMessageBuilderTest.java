package com.tradeflow.oms.fix;

import com.tradeflow.oms.order.Order;
import com.tradeflow.oms.order.OrderSide;
import com.tradeflow.oms.order.OrderType;
import org.junit.jupiter.api.Test;
import quickfix.FieldNotFound;
import quickfix.field.*;
import quickfix.fix44.NewOrderSingle;
import quickfix.fix44.OrderCancelRequest;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

public class FixMessageBuilderTest {

    @Test
    public void testBuildNewOrderSingle() throws FieldNotFound {
        Order order = Order.builder()
                .clOrdId("CLORD-123")
                .traderName("trader")
                .symbol("AAPL")
                .side(OrderSide.BUY)
                .quantity(100)
                .price(BigDecimal.valueOf(150.50))
                .orderType(OrderType.LIMIT)
                .build();

        NewOrderSingle message = FixMessageBuilder.buildNewOrderSingle(order);

        assertEquals("CLORD-123", message.getClOrdID().getValue());
        assertEquals(Side.BUY, message.getSide().getValue());
        assertEquals(OrdType.LIMIT, message.getOrdType().getValue());
        assertEquals(100, (int) message.getOrderQty().getValue());
        assertEquals("AAPL", message.getSymbol().getValue());
        assertEquals(150.50, message.getPrice().getValue(), 0.001);
    }

    @Test
    public void testBuildOrderCancelRequest() throws FieldNotFound {
        Order order = Order.builder()
                .clOrdId("CLORD-456")
                .symbol("MSFT")
                .side(OrderSide.SELL)
                .quantity(200)
                .build();

        OrderCancelRequest message = FixMessageBuilder.buildOrderCancelRequest(order, "CLORD-123");

        assertEquals("CLORD-123", message.getClOrdID().getValue());
        assertEquals("CLORD-456", message.getOrigClOrdID().getValue());
        assertEquals(Side.SELL, message.getSide().getValue());
        assertEquals("MSFT", message.getSymbol().getValue());
        assertEquals(200, (int) message.getOrderQty().getValue());
    }
}
