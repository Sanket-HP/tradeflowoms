package com.tradeflow.oms.execution.dto;

import com.tradeflow.oms.execution.Execution;
import com.tradeflow.oms.order.Order;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-07-15T15:32:36+0530",
    comments = "version: 1.5.5.Final, compiler: javac, environment: Java 17.0.19 (Eclipse Adoptium)"
)
@Component
public class ExecutionMapperImpl implements ExecutionMapper {

    @Override
    public ExecutionResponse toResponse(Execution execution) {
        if ( execution == null ) {
            return null;
        }

        ExecutionResponse.ExecutionResponseBuilder executionResponse = ExecutionResponse.builder();

        executionResponse.orderId( executionOrderId( execution ) );
        executionResponse.id( execution.getId() );
        executionResponse.execId( execution.getExecId() );
        executionResponse.executedQty( execution.getExecutedQty() );
        executionResponse.remainingQty( execution.getRemainingQty() );
        executionResponse.execPrice( execution.getExecPrice() );
        executionResponse.execStatus( execution.getExecStatus() );
        executionResponse.execTime( execution.getExecTime() );

        return executionResponse.build();
    }

    private Long executionOrderId(Execution execution) {
        if ( execution == null ) {
            return null;
        }
        Order order = execution.getOrder();
        if ( order == null ) {
            return null;
        }
        Long id = order.getId();
        if ( id == null ) {
            return null;
        }
        return id;
    }
}
