package br.com.tinnova.veiculosapi.controller;

import br.com.tinnova.veiculosapi.config.TestSecurityConfig;
import br.com.tinnova.veiculosapi.dto.request.VeiculoRequest;
import br.com.tinnova.veiculosapi.dto.response.VeiculoResponse;
import br.com.tinnova.veiculosapi.exception.PlacaDuplicadaException;
import br.com.tinnova.veiculosapi.exception.VeiculoNotFoundException;
import br.com.tinnova.veiculosapi.security.JwtAuthFilter;
import br.com.tinnova.veiculosapi.security.JwtService;
import br.com.tinnova.veiculosapi.security.UserDetailsServiceImpl;
import br.com.tinnova.veiculosapi.service.VeiculoService;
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
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(value = VeiculoController.class,
        excludeFilters = @ComponentScan.Filter(type = FilterType.ASSIGNABLE_TYPE,
                classes = {JwtAuthFilter.class, JwtService.class, UserDetailsServiceImpl.class,
                        br.com.tinnova.veiculosapi.config.SecurityConfig.class}))
@Import(TestSecurityConfig.class)
class VeiculoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private VeiculoService veiculoService;

    private String validJson() throws Exception {
        VeiculoRequest request = new VeiculoRequest();
        request.setMarca("Toyota");
        request.setModelo("Corolla");
        request.setAno(2020);
        request.setCor("Prata");
        request.setPlaca("ABC1D23");
        request.setPrecoBrl(new BigDecimal("100000"));
        return objectMapper.writeValueAsString(request);
    }

    private VeiculoResponse buildVeiculoResponse() {
        VeiculoResponse response = new VeiculoResponse();
        response.setId(UUID.randomUUID());
        response.setMarca("Toyota");
        response.setModelo("Corolla");
        response.setAno(2020);
        response.setCor("Prata");
        response.setPlaca("ABC1D23");
        response.setPrecoUsd(new BigDecimal("20000.0000"));
        response.setPrecoBrl(new BigDecimal("100000.00"));
        response.setCreatedAt(LocalDateTime.now());
        response.setUpdatedAt(LocalDateTime.now());
        return response;
    }

    @Test
    @DisplayName("GET /veiculos sem autenticação deve retornar 401")
    void getVeiculos_semAutenticacao_deveRetornar401() throws Exception {
        mockMvc.perform(get("/veiculos"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(roles = {"USER"})
    @DisplayName("POST /veiculos com role USER deve retornar 403")
    void postVeiculo_comRoleUser_deveRetornar403() throws Exception {
        mockMvc.perform(post("/veiculos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validJson()))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = {"ADMIN"})
    @DisplayName("POST /veiculos com body inválido deve retornar 400 com ErrorResponse")
    void postVeiculo_comRoleAdmin_bodyInvalido_deveRetornar400ComErrorResponse() throws Exception {
        String bodyInvalido = "{\"marca\":\"\",\"modelo\":\"\"}";

        mockMvc.perform(post("/veiculos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bodyInvalido))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"));
    }

    @Test
    @WithMockUser(roles = {"ADMIN"})
    @DisplayName("POST /veiculos com placa duplicada deve retornar 409")
    void postVeiculo_comPlacaDuplicada_deveRetornar409() throws Exception {
        when(veiculoService.create(any())).thenThrow(new PlacaDuplicadaException("ABC1D23"));

        mockMvc.perform(post("/veiculos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validJson()))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }

    @Test
    @WithMockUser(roles = {"USER"})
    @DisplayName("GET /veiculos/{id} não encontrado deve retornar 404")
    void getVeiculoById_naoEncontrado_deveRetornar404() throws Exception {
        UUID id = UUID.randomUUID();
        when(veiculoService.findById(any())).thenThrow(new VeiculoNotFoundException(id));

        mockMvc.perform(get("/veiculos/{id}", id))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(roles = {"ADMIN"})
    @DisplayName("DELETE /veiculos/{id} com Admin deve retornar 204")
    void deleteVeiculo_comAdmin_deveRetornar204() throws Exception {
        doNothing().when(veiculoService).delete(any());

        mockMvc.perform(delete("/veiculos/{id}", UUID.randomUUID()))
                .andExpect(status().isNoContent());
    }

    @Test
    @WithMockUser(roles = {"ADMIN"})
    @DisplayName("POST /veiculos com dados válidos deve retornar 201")
    void postVeiculo_comDadosValidos_deveRetornar201() throws Exception {
        when(veiculoService.create(any())).thenReturn(buildVeiculoResponse());

        mockMvc.perform(post("/veiculos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validJson()))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.marca").value("Toyota"));
    }
}
