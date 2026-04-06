package br.com.tinnova.veiculosapi.controller;

import br.com.tinnova.veiculosapi.config.TestSecurityConfig;
import br.com.tinnova.veiculosapi.dto.request.LoginRequest;
import br.com.tinnova.veiculosapi.dto.response.TokenResponse;
import br.com.tinnova.veiculosapi.security.JwtAuthFilter;
import br.com.tinnova.veiculosapi.security.JwtService;
import br.com.tinnova.veiculosapi.security.UserDetailsServiceImpl;
import br.com.tinnova.veiculosapi.service.AuthService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(value = AuthController.class,
        excludeFilters = @ComponentScan.Filter(type = FilterType.ASSIGNABLE_TYPE,
                classes = {JwtAuthFilter.class, JwtService.class, UserDetailsServiceImpl.class,
                        br.com.tinnova.veiculosapi.config.SecurityConfig.class}))
@Import(TestSecurityConfig.class)
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private AuthService authService;

    @Test
    @DisplayName("POST /auth/login com credenciais válidas deve retornar 200 com token")
    void login_comCredenciaisValidas_deveRetornar200ComToken() throws Exception {
        LoginRequest request = new LoginRequest();
        request.setEmail("admin@tinnova.com");
        request.setSenha("admin123");
        
        TokenResponse response = new TokenResponse();
        response.setToken("jwt-token");
        response.setExpiresIn(86400000);

        when(authService.login(any())).thenReturn(response);

        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value("jwt-token"))
                .andExpect(jsonPath("$.expiresIn").value(86400000));
    }

    @Test
    @DisplayName("POST /auth/login com credenciais inválidas deve retornar 401")
    void login_comCredenciaisInvalidas_deveRetornar401() throws Exception {
        LoginRequest request = new LoginRequest();
        request.setEmail("admin@tinnova.com");
        request.setSenha("senhaerrada");

        when(authService.login(any())).thenThrow(new BadCredentialsException("Credenciais inválidas"));

        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("POST /auth/login com body inválido deve retornar 400")
    void login_comBodyInvalido_deveRetornar400() throws Exception {
        String bodyInvalido = "{\"email\":\"\",\"senha\":\"\"}";

        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bodyInvalido))
                .andExpect(status().isBadRequest());
    }
}
