package com.tradeflow.oms.fix;

import com.tradeflow.oms.order.Order;
import com.tradeflow.oms.order.OrderSide;
import com.tradeflow.oms.order.OrderType;
import quickfix.field.*;
import quickfix.fix44.ExecutionReport;
import quickfix.fix44.NewOrderSingle;
import quickfix.fix44.OrderCancelRequest;
import quickfix.fix44.Reject;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class FixMessageBuilder {

    public static NewOrderSingle buildNewOrderSingle(Order order) {
        char side = order.getSide() == OrderSide.BUY ? Side.BUY : Side.SELL;
        char type = order.getOrderType() == OrderType.MARKET ? OrdType.MARKET : OrdType.LIMIT;

        NewOrderSingle newOrderSingle = new NewOrderSingle(
                new ClOrdID(order.getClOrdId()),
                new Side(side),
                new TransactTime(LocalDateTime.now()),
                new OrdType(type)
        );

        newOrderSingle.set(new OrderQty(order.getQuantity()));
        newOrderSingle.set(new Symbol(order.getSymbol()));
        newOrderSingle.set(new HandlInst('1'));

        if (order.getOrderType() == OrderType.LIMIT) {
            newOrderSingle.set(new Price(order.getPrice().doubleValue()));
        }

        return newOrderSingle;
    }

    public static OrderCancelRequest buildOrderCancelRequest(Order order, String cancelClOrdId) {
        char side = order.getSide() == OrderSide.BUY ? Side.BUY : Side.SELL;

        OrderCancelRequest cancelRequest = new OrderCancelRequest(
                new OrigClOrdID(order.getClOrdId()),
                new ClOrdID(cancelClOrdId),
                new Side(side),
                new TransactTime(LocalDateTime.now())
        );

        cancelRequest.set(new Symbol(order.getSymbol()));
        cancelRequest.set(new OrderQty(order.getQuantity()));

        return cancelRequest;
    }

    public static ExecutionReport buildExecutionReport(
            String orderId,
            String clOrdId,
            String origClOrdId,
            String execId,
            char execType,
            char ordStatus,
            char side,
            double price,
            int quantity,
            int cumQty,
            int leavesQty,
            String symbol
    ) {
        ExecutionReport report = new ExecutionReport(
                new OrderID(orderId),
                new ExecID(execId),
                new ExecType(execType),
                new OrdStatus(ordStatus),
                new Side(side),
                new LeavesQty(leavesQty),
                new CumQty(cumQty),
                new AvgPx(price)
        );

        report.set(new ClOrdID(clOrdId));
        if (origClOrdId != null) {
            report.set(new OrigClOrdID(origClOrdId));
        }
        report.set(new Symbol(symbol));
        report.set(new OrderQty(quantity));
        report.set(new TransactTime(LocalDateTime.now()));

        if (cumQty > 0) {
            report.set(new LastPx(price));
            report.set(new LastQty(cumQty)); // Simplification for demo
        }

        return report;
    }

    public static Reject buildReject(int refSeqNum, int refTagId, String text) {
        Reject reject = new Reject();
        reject.set(new RefSeqNum(refSeqNum));
        if (refTagId > 0) {
            reject.set(new RefTagID(refTagId));
        }
        reject.set(new Text(text));
        return reject;
    }
}
