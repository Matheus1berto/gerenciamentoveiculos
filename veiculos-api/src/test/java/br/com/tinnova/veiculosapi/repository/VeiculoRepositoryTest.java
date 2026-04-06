package br.com.tinnova.veiculosapi.repository;

import br.com.tinnova.veiculosapi.domain.entity.Veiculo;
import br.com.tinnova.veiculosapi.domain.repository.RelatorioMarcaProjection;
import br.com.tinnova.veiculosapi.domain.repository.VeiculoRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.test.context.ActiveProfiles;

import javax.persistence.PersistenceException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DataJpaTest
@ActiveProfiles("test")
class VeiculoRepositoryTest {

    @Autowired
    private VeiculoRepository veiculoRepository;

    @Autowired
    private TestEntityManager entityManager;

    private Veiculo buildAndSaveVeiculo(String placa) {
        return buildAndSaveVeiculo(placa, "Toyota");
    }

    private Veiculo buildAndSaveVeiculo(String placa, String marca) {
        Veiculo veiculo = Veiculo.builder()
                .marca(marca)
                .modelo("Corolla")
                .ano(2020)
                .cor("Prata")
                .placa(placa)
                .precoUsd(new BigDecimal("20000.0000"))
                .ativo(true)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
        entityManager.persistAndFlush(veiculo);
        return veiculo;
    }

    @Test
    @DisplayName("existsByPlacaAndAtivoTrue deve retornar true quando veículo ativo")
    void existsByPlacaAndAtivoTrue_deveRetornarTrue_quandoVeiculoAtivo() {
        buildAndSaveVeiculo("ABC1D23");

        assertTrue(veiculoRepository.existsByPlacaAndAtivoTrue("ABC1D23"));
    }

    @Test
    @DisplayName("existsByPlacaAndAtivoTrue deve retornar false quando veículo deletado")
    void existsByPlacaAndAtivoTrue_deveRetornarFalse_quandoVeiculoDeletado() {
        Veiculo v = buildAndSaveVeiculo("XYZ9Z99");
        v.softDelete();
        entityManager.persistAndFlush(v);

        assertFalse(veiculoRepository.existsByPlacaAndAtivoTrue("XYZ9Z99"));
    }

    @Test
    @DisplayName("findAllByAtivoTrue não deve retornar veículos deletados")
    void findAllByAtivoTrue_naoDeveRetornarVeiculosDeletados() {
        buildAndSaveVeiculo("AAA1A11");
        Veiculo deletado = buildAndSaveVeiculo("BBB2B22");
        deletado.softDelete();
        entityManager.persistAndFlush(deletado);

        Page<Veiculo> result = veiculoRepository.findAllByAtivoTrue(Pageable.unpaged());

        assertEquals(1, result.getTotalElements());
    }

    @Test
    @DisplayName("placa única deve lançar exceção quando duplicada")
    void placaUnica_deveLancarExcecao_quandoDuplicada() {
        buildAndSaveVeiculo("CCC3C33");

        Veiculo duplicado = Veiculo.builder()
                .marca("Honda")
                .modelo("Civic")
                .ano(2021)
                .cor("Preto")
                .placa("CCC3C33")
                .precoUsd(new BigDecimal("25000.0000"))
                .ativo(true)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        assertThrows(PersistenceException.class, () -> {
            entityManager.persistAndFlush(duplicado);
        });
    }

    @Test
    @DisplayName("countByMarca deve agrupar corretamente")
    void countByMarca_deveAgruparCorretamente() {
        buildAndSaveVeiculo("DDD1D11", "Toyota");
        buildAndSaveVeiculo("EEE2E22", "Toyota");
        buildAndSaveVeiculo("FFF3F33", "Honda");

        List<RelatorioMarcaProjection> result = veiculoRepository.countByMarca();

        assertFalse(result.isEmpty());
        RelatorioMarcaProjection toyota = result.stream()
                .filter(r -> "Toyota".equals(r.getMarca()))
                .findFirst()
                .orElse(null);

        assertNotNull(toyota);
        assertEquals(2L, toyota.getQuantidade());
    }

    @Test
    @DisplayName("existsByPlacaAndIdNotAndAtivoTrue deve verificar duplicidade excluindo próprio ID")
    void existsByPlacaAndIdNotAndAtivoTrue_deveVerificarDuplicidadeExcluindoProprioId() {
        Veiculo v1 = buildAndSaveVeiculo("GGG1G11");
        buildAndSaveVeiculo("HHH2H22");

        assertFalse(veiculoRepository.existsByPlacaAndIdNotAndAtivoTrue("GGG1G11", v1.getId()));
        assertTrue(veiculoRepository.existsByPlacaAndIdNotAndAtivoTrue("HHH2H22", v1.getId()));
    }
}
