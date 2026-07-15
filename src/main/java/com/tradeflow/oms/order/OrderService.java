package com.tradeflow.oms.order;

import com.tradeflow.oms.common.audit.AuditLogService;
import com.tradeflow.oms.common.exception.BadRequestException;
import com.tradeflow.oms.common.exception.ResourceNotFoundException;
import com.tradeflow.oms.fix.FixMessageBuilder;
import com.tradeflow.oms.order.dto.OrderRequest;
import com.tradeflow.oms.order.dto.OrderResponse;
import com.tradeflow.oms.order.dto.OrderMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import quickfix.Session;
import quickfix.SessionID;
import quickfix.SessionNotFound;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderService {

    private final OrderRepository orderRepository;
    private final OrderMapper orderMapper;
    private final AuditLogService auditLogService;

    @Transactional
    public OrderResponse createOrder(OrderRequest request, String username) {
        log.info("Creating new order for symbol={} side={} quantity={}", request.getSymbol(), request.getSide(), request.getQuantity());

        // Create entity
        Order order = orderMapper.toEntity(request);
        order.setClOrdId("CLORD-" + UUID.randomUUID().toString().substring(0, 12).toUpperCase());
        order.setTraderName(username);
        order.setStatus(OrderStatus.PENDING_NEW);

        Order savedOrder = orderRepository.save(order);
        auditLogService.log(username, "SUBMIT_ORDER", "Submitted order with clOrdId=" + savedOrder.getClOrdId());

        // Send to FIX engine
        sendNewOrderSingle(savedOrder);

        return orderMapper.toResponse(savedOrder);
    }

    @Transactional
    public OrderResponse cancelOrder(Long id, String username) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + id));

        if (order.getStatus() == OrderStatus.FILLED || 
            order.getStatus() == OrderStatus.CANCELED || 
            order.getStatus() == OrderStatus.REJECTED) {
            throw new BadRequestException("Order cannot be canceled because its status is " + order.getStatus());
        }

        order.setStatus(OrderStatus.PENDING_CANCEL);
        Order updatedOrder = orderRepository.save(order);
        auditLogService.log(username, "CANCEL_ORDER", "Requested cancellation for order clOrdId=" + updatedOrder.getClOrdId());

        // Send cancel request to FIX engine
        sendOrderCancelRequest(updatedOrder);

        return orderMapper.toResponse(updatedOrder);
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> getAllOrders() {
        return orderRepository.findAll().stream()
                .map(orderMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public OrderResponse getOrderById(Long id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + id));
        return orderMapper.toResponse(order);
    }

    @Transactional
    public OrderResponse updateOrder(Long id, OrderRequest request) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + id));

        if (order.getStatus() != OrderStatus.PENDING_NEW && order.getStatus() != OrderStatus.NEW) {
            throw new BadRequestException("Only pending or new orders can be modified");
        }

        order.setSymbol(request.getSymbol());
        order.setSide(request.getSide());
        order.setQuantity(request.getQuantity());
        order.setPrice(request.getPrice());
        order.setOrderType(request.getOrderType());

        Order saved = orderRepository.save(order);
        return orderMapper.toResponse(saved);
    }

    @Transactional
    public void deleteOrder(Long id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + id));
        orderRepository.delete(order);
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> searchOrders(String symbol, OrderSide side, OrderStatus status, String traderName) {
        return orderRepository.searchOrders(symbol, side, status, traderName).stream()
                .map(orderMapper::toResponse)
                .collect(Collectors.toList());
    }

    private void sendNewOrderSingle(Order order) {
        try {
            quickfix.Message message = FixMessageBuilder.buildNewOrderSingle(order);
            SessionID sessionId = new SessionID("FIX.4.4", "OMS_INITIATOR", "EXCHANGE_SIMULATOR");
            log.info("Sending NewOrderSingle (35=D) to target session: {}", sessionId);
            boolean sent = Session.sendToTarget(message, sessionId);
            if (!sent) {
                throw new SessionNotFound("Could not send message to FIX Session");
            }
        } catch (SessionNotFound ex) {
            log.error("FIX Session not connected, rejecting order: {}", ex.getMessage());
            order.setStatus(OrderStatus.REJECTED);
            orderRepository.save(order);
        }
    }

    private void sendOrderCancelRequest(Order order) {
        try {
            String cancelClOrdId = "CLORD-" + UUID.randomUUID().toString().substring(0, 12).toUpperCase() + "-C";
            quickfix.Message message = FixMessageBuilder.buildOrderCancelRequest(order, cancelClOrdId);
            SessionID sessionId = new SessionID("FIX.4.4", "OMS_INITIATOR", "EXCHANGE_SIMULATOR");
            log.info("Sending OrderCancelRequest (35=F) with cancelClOrdId={} for original order={}", cancelClOrdId, order.getClOrdId());
            boolean sent = Session.sendToTarget(message, sessionId);
            if (!sent) {
                throw new SessionNotFound("Could not send cancel to FIX Session");
            }
        } catch (SessionNotFound ex) {
            log.error("FIX Session not connected for cancellation: {}", ex.getMessage());
            order.setStatus(OrderStatus.REJECTED); // Or keep it in original status
            orderRepository.save(order);
        }
    }
}
