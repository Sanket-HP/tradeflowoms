package com.tradeflow.oms.order.dto;

import com.tradeflow.oms.order.Order;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-07-15T15:32:36+0530",
    comments = "version: 1.5.5.Final, compiler: javac, environment: Java 17.0.19 (Eclipse Adoptium)"
)
@Component
public class OrderMapperImpl implements OrderMapper {

    @Override
    public OrderResponse toResponse(Order order) {
        if ( order == null ) {
            return null;
        }

        OrderResponse.OrderResponseBuilder orderResponse = OrderResponse.builder();

        orderResponse.id( order.getId() );
        orderResponse.clOrdId( order.getClOrdId() );
        orderResponse.traderName( order.getTraderName() );
        orderResponse.symbol( order.getSymbol() );
        orderResponse.side( order.getSide() );
        orderResponse.quantity( order.getQuantity() );
        orderResponse.price( order.getPrice() );
        orderResponse.orderType( order.getOrderType() );
        orderResponse.status( order.getStatus() );
        orderResponse.createdAt( order.getCreatedAt() );
        orderResponse.updatedAt( order.getUpdatedAt() );

        return orderResponse.build();
    }

    @Override
    public Order toEntity(OrderRequest request) {
        if ( request == null ) {
            return null;
        }

        Order.OrderBuilder order = Order.builder();

        order.symbol( request.getSymbol() );
        order.side( request.getSide() );
        order.quantity( request.getQuantity() );
        order.price( request.getPrice() );
        order.orderType( request.getOrderType() );

        return order.build();
    }
}
