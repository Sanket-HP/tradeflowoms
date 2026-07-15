package com.tradeflow.oms.fix;

import lombok.extern.slf4j.Slf4j;
import quickfix.FieldNotFound;
import quickfix.fix44.ExecutionReport;
import quickfix.fix44.Reject;

import java.math.BigDecimal;

@Slf4j
public class FixMessageParser {

    public static ParsedExecutionReport parseExecutionReport(ExecutionReport report) {
        try {
            String orderId = report.isSetOrderID() ? report.getOrderID().getValue() : null;
            String clOrdId = report.isSetClOrdID() ? report.getClOrdID().getValue() : null;
            String origClOrdId = report.isSetOrigClOrdID() ? report.getOrigClOrdID().getValue() : null;
            String execId = report.isSetExecID() ? report.getExecID().getValue() : null;
            char execType = report.getExecType().getValue();
            char ordStatus = report.getOrdStatus().getValue();
            char side = report.getSide().getValue();
            double avgPx = report.isSetAvgPx() ? report.getAvgPx().getValue() : 0.0;
            double cumQty = report.isSetCumQty() ? report.getCumQty().getValue() : 0.0;
            double leavesQty = report.isSetLeavesQty() ? report.getLeavesQty().getValue() : 0.0;
            String symbol = report.isSetSymbol() ? report.getSymbol().getValue() : null;

            return ParsedExecutionReport.builder()
                    .orderId(orderId)
                    .clOrdId(clOrdId)
                    .origClOrdId(origClOrdId)
                    .execId(execId)
                    .execType(execType)
                    .ordStatus(ordStatus)
                    .side(side)
                    .averagePrice(BigDecimal.valueOf(avgPx))
                    .cumQty((int) cumQty)
                    .leavesQty((int) leavesQty)
                    .symbol(symbol)
                    .build();

        } catch (FieldNotFound ex) {
            log.error("Failed to parse ExecutionReport: {}", ex.getMessage(), ex);
            throw new RuntimeException("Failed to parse ExecutionReport due to missing required field", ex);
        }
    }

    public static ParsedReject parseReject(Reject reject) {
        try {
            int refSeqNum = reject.isSetRefSeqNum() ? reject.getRefSeqNum().getValue() : -1;
            int refTagId = reject.isSetRefTagID() ? reject.getRefTagID().getValue() : -1;
            String text = reject.isSetText() ? reject.getText().getValue() : "";

            return ParsedReject.builder()
                    .refSeqNum(refSeqNum)
                    .refTagId(refTagId)
                    .text(text)
                    .build();
        } catch (FieldNotFound ex) {
            log.error("Failed to parse Reject: {}", ex.getMessage(), ex);
            throw new RuntimeException("Failed to parse Reject", ex);
        }
    }

    @lombok.Data
    @lombok.Builder
    public static class ParsedExecutionReport {
        private String orderId;
        private String clOrdId;
        private String origClOrdId;
        private String execId;
        private char execType;
        private char ordStatus;
        private char side;
        private BigDecimal averagePrice;
        private int cumQty;
        private int leavesQty;
        private String symbol;
    }

    @lombok.Data
    @lombok.Builder
    public static class ParsedReject {
        private int refSeqNum;
        private int refTagId;
        private String text;
    }
}
