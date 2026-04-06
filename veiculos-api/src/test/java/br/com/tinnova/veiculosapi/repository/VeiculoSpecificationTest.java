package br.com.tinnova.veiculosapi.repository;

import br.com.tinnova.veiculosapi.domain.entity.Veiculo;
import br.com.tinnova.veiculosapi.domain.repository.VeiculoRepository;
import br.com.tinnova.veiculosapi.domain.repository.VeiculoSpecification;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

@DataJpaTest
@ActiveProfiles("test")
class VeiculoSpecificationTest {

    @Autowired
    private VeiculoRepository veiculoRepository;

    @Autowired
    private TestEntityManager entityManager;

    private Veiculo saveVeiculo(String marca, String modelo, int ano, String cor, String placa, String precoUsd) {
        Veiculo veiculo = Veiculo.builder()
                .marca(marca)
                .modelo(modelo)
                .ano(ano)
                .cor(cor)
                .placa(placa)
                .precoUsd(new BigDecimal(precoUsd))
                .ativo(true)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
        entityManager.persistAndFlush(veiculo);
        return veiculo;
    }

    @Test
    @DisplayName("combineFilters deve filtrar por marca, ano, cor e faixa de preço")
    void combineFilters_deveAplicarTodosOsFiltros() {
        saveVeiculo("Toyota", "Corolla", 2020, "Prata", "AAA1A11", "20000.0000");
        saveVeiculo("Toyota", "Yaris", 2020, "Branco", "BBB2B22", "18000.0000");
        saveVeiculo("Honda", "Civic", 2021, "Preto", "CCC3C33", "25000.0000");

        Page<Veiculo> page = veiculoRepository.findAll(
                VeiculoSpecification.combineFilters("toy", 2020, "pra", new BigDecimal("19000.0000"), new BigDecimal("21000.0000")),
                PageRequest.of(0, 10)
        );

        assertEquals(1, page.getTotalElements());
        assertEquals("AAA1A11", page.getContent().get(0).getPlaca());
    }

    @Test
    @DisplayName("combineFilters deve respeitar limite mínimo e máximo de preço isolados")
    void combineFilters_deveAplicarFaixaPrecoParcial() {
        saveVeiculo("Toyota", "Corolla", 2020, "Prata", "DDD4D44", "20000.0000");
        saveVeiculo("Honda", "City", 2022, "Cinza", "EEE5E55", "30000.0000");

        Page<Veiculo> pageMin = veiculoRepository.findAll(
                VeiculoSpecification.combineFilters(null, null, null, new BigDecimal("25000.0000"), null),
                PageRequest.of(0, 10)
        );
        Page<Veiculo> pageMax = veiculoRepository.findAll(
                VeiculoSpecification.combineFilters(null, null, null, null, new BigDecimal("21000.0000")),
                PageRequest.of(0, 10)
        );

        assertEquals(1, pageMin.getTotalElements());
        assertEquals("EEE5E55", pageMin.getContent().get(0).getPlaca());
        assertEquals(1, pageMax.getTotalElements());
        assertEquals("DDD4D44", pageMax.getContent().get(0).getPlaca());
    }

    @Test
    @DisplayName("combineFilters não deve retornar veículo com soft delete")
    void combineFilters_naoDeveRetornarSoftDeleted() {
        Veiculo ativo = saveVeiculo("Ford", "Ka", 2019, "Azul", "FFF6F66", "15000.0000");
        Veiculo inativo = saveVeiculo("Ford", "Ka", 2019, "Azul", "GGG7G77", "15500.0000");
        inativo.softDelete();
        entityManager.persistAndFlush(inativo);

        Page<Veiculo> page = veiculoRepository.findAll(
                VeiculoSpecification.combineFilters("ford", 2019, "azul", null, null),
                PageRequest.of(0, 10)
        );

        assertEquals(1, page.getTotalElements());
        assertFalse(page.getContent().stream().anyMatch(v -> v.getPlaca().equals("GGG7G77")));
        assertEquals(ativo.getPlaca(), page.getContent().get(0).getPlaca());
    }
}
