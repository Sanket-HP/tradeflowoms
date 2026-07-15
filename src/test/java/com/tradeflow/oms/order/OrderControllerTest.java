package com.tradeflow.oms.order;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tradeflow.oms.order.dto.OrderRequest;
import com.tradeflow.oms.order.dto.OrderResponse;
import com.tradeflow.oms.security.JwtTokenProvider;
import com.tradeflow.oms.security.UserDetailsServiceImpl;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = OrderController.class)
@AutoConfigureMockMvc(addFilters = false) // Disable security filters for simpler controller testing
public class OrderControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private OrderService orderService;

    @MockBean
    private JwtTokenProvider jwtTokenProvider;

    @MockBean
    private UserDetailsServiceImpl userDetailsService;

    @Test
    @WithMockUser(username = "trader")
    public void testCreateOrderSuccess() throws Exception {
        OrderRequest request = OrderRequest.builder()
                .symbol("AAPL")
                .side(OrderSide.BUY)
                .quantity(100)
                .price(BigDecimal.valueOf(150.00))
                .orderType(OrderType.LIMIT)
                .build();

        OrderResponse response = OrderResponse.builder()
                .id(1L)
                .clOrdId("CLORD-1234")
                .traderName("trader")
                .symbol("AAPL")
                .side(OrderSide.BUY)
                .quantity(100)
                .price(BigDecimal.valueOf(150.00))
                .orderType(OrderType.LIMIT)
                .status(OrderStatus.PENDING_NEW)
                .build();

        when(orderService.createOrder(any(OrderRequest.class), eq("trader"))).thenReturn(response);

        mockMvc.perform(post("/api/v1/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.clOrdId").value("CLORD-1234"))
                .andExpect(jsonPath("$.data.status").value("PENDING_NEW"));

        verify(orderService, times(1)).createOrder(any(OrderRequest.class), eq("trader"));
    }

    @Test
    public void testGetOrdersSuccess() throws Exception {
        OrderResponse orderResponse = OrderResponse.builder()
                .id(1L)
                .clOrdId("CLORD-1234")
                .symbol("AAPL")
                .side(OrderSide.BUY)
                .quantity(100)
                .price(BigDecimal.valueOf(150.00))
                .status(OrderStatus.NEW)
                .build();

        when(orderService.searchOrders(any(), any(), any(), any())).thenReturn(List.of(orderResponse));

        mockMvc.perform(get("/api/v1/orders")
                        .param("symbol", "AAPL")
                        .param("side", "BUY"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data[0].symbol").value("AAPL"));

        verify(orderService, times(1)).searchOrders(eq("AAPL"), eq(OrderSide.BUY), any(), any());
    }

    @Test
    public void testGetOrderByIdSuccess() throws Exception {
        OrderResponse orderResponse = OrderResponse.builder()
                .id(1L)
                .clOrdId("CLORD-1234")
                .symbol("AAPL")
                .side(OrderSide.BUY)
                .quantity(100)
                .price(BigDecimal.valueOf(150.00))
                .status(OrderStatus.NEW)
                .build();

        when(orderService.getOrderById(1L)).thenReturn(orderResponse);

        mockMvc.perform(get("/api/v1/orders/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.id").value(1))
                .andExpect(jsonPath("$.data.symbol").value("AAPL"));

        verify(orderService, times(1)).getOrderById(1L);
    }

    @Test
    public void testUpdateOrderSuccess() throws Exception {
        OrderRequest request = OrderRequest.builder()
                .symbol("AAPL")
                .side(OrderSide.BUY)
                .quantity(200)
                .price(BigDecimal.valueOf(155.00))
                .orderType(OrderType.LIMIT)
                .build();

        OrderResponse response = OrderResponse.builder()
                .id(1L)
                .clOrdId("CLORD-1234")
                .symbol("AAPL")
                .side(OrderSide.BUY)
                .quantity(200)
                .price(BigDecimal.valueOf(155.00))
                .status(OrderStatus.NEW)
                .build();

        when(orderService.updateOrder(eq(1L), any(OrderRequest.class))).thenReturn(response);

        mockMvc.perform(put("/api/v1/orders/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.quantity").value(200));

        verify(orderService, times(1)).updateOrder(eq(1L), any(OrderRequest.class));
    }

    @Test
    public void testDeleteOrderSuccess() throws Exception {
        doNothing().when(orderService).deleteOrder(1L);

        mockMvc.perform(delete("/api/v1/orders/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Order deleted successfully"));

        verify(orderService, times(1)).deleteOrder(1L);
    }

    @Test
    @WithMockUser(username = "trader")
    public void testCancelOrderSuccess() throws Exception {
        OrderResponse response = OrderResponse.builder()
                .id(1L)
                .clOrdId("CLORD-1234")
                .status(OrderStatus.PENDING_CANCEL)
                .build();

        when(orderService.cancelOrder(eq(1L), eq("trader"))).thenReturn(response);

        mockMvc.perform(post("/api/v1/orders/1/cancel"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.status").value("PENDING_CANCEL"));

        verify(orderService, times(1)).cancelOrder(eq(1L), eq("trader"));
    }
}
