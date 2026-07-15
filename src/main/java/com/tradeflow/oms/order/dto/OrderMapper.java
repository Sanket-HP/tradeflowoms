package com.tradeflow.oms.order.dto;

import com.tradeflow.oms.order.Order;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface OrderMapper {
    OrderResponse toResponse(Order order);
    
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "clOrdId", ignore = true)
    @Mapping(target = "traderName", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    Order toEntity(OrderRequest request);
}
