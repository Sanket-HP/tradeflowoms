package com.tradeflow.oms.order;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    Optional<Order> findByClOrdId(String clOrdId);

    @Query("SELECT o FROM Order o WHERE " +
           "(:symbol IS NULL OR LOWER(o.symbol) LIKE LOWER(CONCAT('%', :symbol, '%'))) AND " +
           "(:side IS NULL OR o.side = :side) AND " +
           "(:status IS NULL OR o.status = :status) AND " +
           "(:traderName IS NULL OR LOWER(o.traderName) LIKE LOWER(CONCAT('%', :traderName, '%')))")
    List<Order> searchOrders(
            @Param("symbol") String symbol,
            @Param("side") OrderSide side,
            @Param("status") OrderStatus status,
            @Param("traderName") String traderName
    );
}
