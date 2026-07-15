package com.tradeflow.oms;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class TradeFlowOmsApplication {
    public static void main(String[] args) {
        SpringApplication.run(TradeFlowOmsApplication.class, args);
    }
}
