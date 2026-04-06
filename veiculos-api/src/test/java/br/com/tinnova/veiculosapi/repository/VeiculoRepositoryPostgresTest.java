package br.com.tinnova.veiculosapi.repository;

import br.com.tinnova.veiculosapi.domain.entity.Veiculo;
import br.com.tinnova.veiculosapi.domain.repository.VeiculoRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import javax.persistence.PersistenceException;
import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DataJpaTest
@Testcontainers
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class VeiculoRepositoryPostgresTest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine");

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
        registry.add("spring.datasource.driver-class-name", () -> "org.postgresql.Driver");
        registry.add("spring.jpa.database-platform", () -> "org.hibernate.dialect.PostgreSQLDialect");
        registry.add("spring.jpa.hibernate.ddl-auto", () -> "create-drop");
        registry.add("spring.flyway.enabled", () -> "false");
    }

    @Autowired
    private VeiculoRepository veiculoRepository;

    @Autowired
    private TestEntityManager entityManager;

    @Test
    @DisplayName("constraint de placa única deve funcionar no PostgreSQL")
    void placaUnica_deveFuncionarNoPostgreSql() {
        Veiculo primeiro = Veiculo.builder()
                .marca("Toyota")
                .modelo("Corolla")
                .ano(2020)
                .cor("Prata")
                .placa("PPP1P11")
                .precoUsd(new BigDecimal("20000.0000"))
                .ativo(true)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
        entityManager.persistAndFlush(primeiro);

        Veiculo duplicado = Veiculo.builder()
                .marca("Honda")
                .modelo("Civic")
                .ano(2021)
                .cor("Preto")
                .placa("PPP1P11")
                .precoUsd(new BigDecimal("25000.0000"))
                .ativo(true)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        assertThrows(PersistenceException.class, () -> entityManager.persistAndFlush(duplicado));
    }

    @Test
    @DisplayName("findAllByAtivoTrue deve respeitar soft delete no PostgreSQL")
    void findAllByAtivoTrue_deveRespeitarSoftDeleteNoPostgreSql() {
        Veiculo ativo = Veiculo.builder()
                .marca("Ford")
                .modelo("Ka")
                .ano(2019)
                .cor("Azul")
                .placa("QQQ2Q22")
                .precoUsd(new BigDecimal("15000.0000"))
                .ativo(true)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
        entityManager.persistAndFlush(ativo);

        Veiculo inativo = Veiculo.builder()
                .marca("Ford")
                .modelo("Ka")
                .ano(2019)
                .cor("Azul")
                .placa("RRR3R33")
                .precoUsd(new BigDecimal("15500.0000"))
                .ativo(true)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
        inativo.softDelete();
        entityManager.persistAndFlush(inativo);

        Page<Veiculo> page = veiculoRepository.findAllByAtivoTrue(Pageable.unpaged());
        assertEquals(1, page.getTotalElements());
        assertTrue(page.getContent().stream().allMatch(Veiculo::isAtivo));
    }
}
