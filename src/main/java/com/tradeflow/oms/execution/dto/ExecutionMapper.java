package com.tradeflow.oms.execution.dto;

import com.tradeflow.oms.execution.Execution;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ExecutionMapper {
    @Mapping(target = "orderId", source = "order.id")
    ExecutionResponse toResponse(Execution execution);
}
