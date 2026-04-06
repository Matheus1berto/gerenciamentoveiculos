package br.com.tinnova.veiculosapi.integration;

import br.com.tinnova.veiculosapi.domain.entity.Usuario;
import br.com.tinnova.veiculosapi.domain.enums.Role;
import br.com.tinnova.veiculosapi.domain.repository.UsuarioRepository;
import br.com.tinnova.veiculosapi.dto.request.LoginRequest;
import br.com.tinnova.veiculosapi.dto.request.VeiculoPatchRequest;
import br.com.tinnova.veiculosapi.dto.request.VeiculoRequest;
import br.com.tinnova.veiculosapi.dto.response.TokenResponse;
import br.com.tinnova.veiculosapi.dto.response.VeiculoResponse;
import br.com.tinnova.veiculosapi.service.CotacaoService;
import org.apache.http.impl.client.HttpClients;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.web.client.RestTemplate;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.math.BigDecimal;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Testcontainers
class VeiculoFluxoIntegrationTest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine");

    @Container
    static GenericContainer<?> redis = new GenericContainer<>("redis:7-alpine")
            .withExposedPorts(6379)
            .withCommand("redis-server", "--requirepass", "redis123");

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
        registry.add("spring.datasource.driver-class-name", () -> "org.postgresql.Driver");
        registry.add("spring.jpa.database-platform", () -> "org.hibernate.dialect.PostgreSQLDialect");
        registry.add("spring.data.redis.host", redis::getHost);
        registry.add("spring.data.redis.port", () -> redis.getMappedPort(6379));
        registry.add("spring.data.redis.password", () -> "redis123");
        registry.add("spring.jpa.hibernate.ddl-auto", () -> "create-drop");
        registry.add("spring.flyway.enabled", () -> "false");
        registry.add("jwt.secret", () -> "dGVzdFNlY3JldEtleUZvclRlc3RpbmdQdXJwb3NlT25seTEyMzQ1Njc4OTAxMjM=");
        registry.add("jwt.expiration", () -> "3600000");
    }

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;
    
    private RestTemplate patchRestTemplate;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @MockBean
    private CotacaoService cotacaoService;

    @BeforeEach
    void setUp() {
        jdbcTemplate.execute("DELETE FROM veiculos");

        if (usuarioRepository.findByEmailAndAtivoTrue("admin@tinnova.com").isEmpty()) {
            Usuario admin = Usuario.builder()
                    .nome("Administrador")
                    .email("admin@tinnova.com")
                    .senha(passwordEncoder.encode("admin123"))
                    .role(Role.ADMIN)
                    .ativo(true)
                    .build();
            usuarioRepository.save(admin);
        }
        
        // Configure RestTemplate with Apache HttpClient for PATCH support
        patchRestTemplate = new RestTemplate(new HttpComponentsClientHttpRequestFactory(HttpClients.createDefault()));

        when(cotacaoService.convertBrlToUsd(any())).thenReturn(new BigDecimal("20000.0000"));
        when(cotacaoService.convertUsdToBrl(any())).thenReturn(new BigDecimal("100000.00"));
        when(cotacaoService.getUsdToBrlRate()).thenReturn(new BigDecimal("5.0000"));
    }

    @Test
    @DisplayName("Fluxo de consulta: login, criar, listar, filtrar e detalhar")
    void fluxoConsulta() {
        String token = loginAsAdmin();
        VeiculoResponse createdVeiculo = createVehicle(token);
        HttpEntity<Void> authEntity = new HttpEntity<>(buildAuthHeaders(token));

        ResponseEntity<Map<String, Object>> listResponse = restTemplate.exchange(
                "/veiculos", HttpMethod.GET, authEntity, new ParameterizedTypeReference<>() {});
        assertEquals(HttpStatus.OK, listResponse.getStatusCode());
        assertNotNull(listResponse.getBody());

        ResponseEntity<Map<String, Object>> filterResponse = restTemplate.exchange(
                "/veiculos?marca=Toyota", HttpMethod.GET, authEntity, new ParameterizedTypeReference<>() {});
        assertEquals(HttpStatus.OK, filterResponse.getStatusCode());

        ResponseEntity<VeiculoResponse> getByIdResponse = restTemplate.exchange(
                "/veiculos/" + createdVeiculo.getId(), HttpMethod.GET, authEntity, VeiculoResponse.class);
        assertEquals(HttpStatus.OK, getByIdResponse.getStatusCode());
        assertNotNull(getByIdResponse.getBody());
        assertEquals("Toyota", getByIdResponse.getBody().getMarca());
    }

    @Test
    @DisplayName("Fluxo de alteração: patch e delete")
    void fluxoAlteracao() {
        String token = loginAsAdmin();
        VeiculoResponse createdVeiculo = createVehicle(token);
        HttpHeaders headers = buildAuthHeaders(token);

        VeiculoPatchRequest patchRequest = new VeiculoPatchRequest();
        patchRequest.setCor("Vermelho");
        HttpEntity<VeiculoPatchRequest> patchEntity = new HttpEntity<>(patchRequest, headers);
        ResponseEntity<VeiculoResponse> patchResponse = patchRestTemplate.exchange(
                "http://localhost:" + port + "/veiculos/" + createdVeiculo.getId(),
                HttpMethod.PATCH, patchEntity, VeiculoResponse.class);
        assertEquals(HttpStatus.OK, patchResponse.getStatusCode());
        assertNotNull(patchResponse.getBody());
        assertEquals("Vermelho", patchResponse.getBody().getCor());

        HttpEntity<Void> authEntity = new HttpEntity<>(headers);
        ResponseEntity<Void> deleteResponse = restTemplate.exchange(
                "/veiculos/" + createdVeiculo.getId(), HttpMethod.DELETE, authEntity, Void.class);
        assertEquals(HttpStatus.NO_CONTENT, deleteResponse.getStatusCode());

        ResponseEntity<Object> getAfterDeleteResponse = restTemplate.exchange(
                "/veiculos/" + createdVeiculo.getId(), HttpMethod.GET, authEntity, Object.class);
        assertEquals(HttpStatus.NOT_FOUND, getAfterDeleteResponse.getStatusCode());
    }

    @Test
    @DisplayName("Requisição sem token deve retornar 401")
    void requisicaoSemToken_deveRetornar401() {
        ResponseEntity<Object> response = restTemplate.getForEntity("/veiculos", Object.class);

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
    }

    private String loginAsAdmin() {
        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setEmail("admin@tinnova.com");
        loginRequest.setSenha("admin123");

        ResponseEntity<TokenResponse> loginResponse = restTemplate.postForEntity(
                "/auth/login", loginRequest, TokenResponse.class);
        assertEquals(HttpStatus.OK, loginResponse.getStatusCode());
        assertNotNull(loginResponse.getBody());
        return loginResponse.getBody().getToken();
    }

    private VeiculoResponse createVehicle(String token) {
        VeiculoRequest createRequest = new VeiculoRequest();
        createRequest.setMarca("Toyota");
        createRequest.setModelo("Corolla");
        createRequest.setAno(2020);
        createRequest.setCor("Prata");
        createRequest.setPlaca("ABC1D23");
        createRequest.setPrecoBrl(new BigDecimal("100000"));

        HttpEntity<VeiculoRequest> createEntity = new HttpEntity<>(createRequest, buildAuthHeaders(token));
        ResponseEntity<VeiculoResponse> createResponse = restTemplate.postForEntity(
                "/veiculos", createEntity, VeiculoResponse.class);

        assertEquals(HttpStatus.CREATED, createResponse.getStatusCode());
        assertNotNull(createResponse.getBody());
        assertNotNull(createResponse.getHeaders().getLocation());
        return createResponse.getBody();
    }

    private HttpHeaders buildAuthHeaders(String token) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        headers.setContentType(MediaType.APPLICATION_JSON);
        return headers;
    }
}
