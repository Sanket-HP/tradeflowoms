package com.tradeflow.oms.auth;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tradeflow.oms.auth.dto.*;
import com.tradeflow.oms.security.JwtTokenProvider;
import com.tradeflow.oms.security.UserDetailsServiceImpl;
import com.tradeflow.oms.user.User;
import com.tradeflow.oms.user.UserService;
import com.tradeflow.oms.user.dto.UserMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = AuthController.class)
@AutoConfigureMockMvc(addFilters = false) // Disable security filters for simple controller testing
public class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private AuthService authService;

    @MockBean
    private UserService userService;

    @MockBean
    private UserMapper userMapper;

    @MockBean
    private JwtTokenProvider jwtTokenProvider;

    @MockBean
    private UserDetailsServiceImpl userDetailsService;

    @Test
    public void testRegisterUserSuccess() throws Exception {
        RegisterRequest request = RegisterRequest.builder()
                .username("testtrader")
                .email("test@tradeflow.com")
                .password("password123")
                .roles(java.util.Set.of("TRADER"))
                .build();

        doNothing().when(authService).registerUser(any(RegisterRequest.class));

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("User registered successfully"));

        verify(authService, times(1)).registerUser(any(RegisterRequest.class));
    }

    @Test
    public void testAuthenticateUserSuccess() throws Exception {
        LoginRequest request = LoginRequest.builder()
                .username("trader")
                .password("password")
                .build();

        JwtAuthenticationResponse response = JwtAuthenticationResponse.builder()
                .accessToken("mock-jwt-token")
                .refreshToken("mock-refresh-token")
                .username("trader")
                .email("trader@tradeflow.com")
                .roles(List.of("ROLE_TRADER"))
                .build();

        when(authService.authenticateUser(any(LoginRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.accessToken").value("mock-jwt-token"))
                .andExpect(jsonPath("$.data.username").value("trader"));

        verify(authService, times(1)).authenticateUser(any(LoginRequest.class));
    }

    @Test
    public void testRefreshAccessTokenSuccess() throws Exception {
        TokenRefreshRequest request = new TokenRefreshRequest();
        request.setRefreshToken("mock-refresh-token");

        JwtAuthenticationResponse response = JwtAuthenticationResponse.builder()
                .accessToken("new-mock-jwt-token")
                .refreshToken("mock-refresh-token")
                .username("trader")
                .email("trader@tradeflow.com")
                .roles(List.of("ROLE_TRADER"))
                .build();

        when(authService.refreshAccessToken(any(TokenRefreshRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/v1/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.accessToken").value("new-mock-jwt-token"));

        verify(authService, times(1)).refreshAccessToken(any(TokenRefreshRequest.class));
    }

    @Test
    @WithMockUser(username = "trader")
    public void testGetCurrentUserProfile() throws Exception {
        User user = User.builder()
                .id(1L)
                .username("trader")
                .email("trader@tradeflow.com")
                .build();

        UserProfileResponse response = UserProfileResponse.builder()
                .id(1L)
                .username("trader")
                .email("trader@tradeflow.com")
                .roles(List.of("TRADER"))
                .build();

        when(userService.getUserByUsername("trader")).thenReturn(user);
        when(userMapper.toProfileResponse(any(User.class))).thenReturn(response);

        mockMvc.perform(get("/api/v1/auth/profile"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.username").value("trader"))
                .andExpect(jsonPath("$.data.email").value("trader@tradeflow.com"));

        verify(userService, times(1)).getUserByUsername("trader");
    }
}
