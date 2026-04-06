package br.com.tinnova.veiculosapi.domain.repository;

import br.com.tinnova.veiculosapi.domain.entity.Veiculo;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface VeiculoRepository extends JpaRepository<Veiculo, UUID>, JpaSpecificationExecutor<Veiculo> {

    boolean existsByPlacaAndAtivoTrue(String placa);

    boolean existsByPlacaAndIdNotAndAtivoTrue(String placa, UUID id);

    Page<Veiculo> findAllByAtivoTrue(Pageable pageable);

    @Query("SELECT v.marca as marca, COUNT(v) as quantidade FROM Veiculo v WHERE v.ativo = true GROUP BY v.marca ORDER BY quantidade DESC")
    List<RelatorioMarcaProjection> countByMarca();
}
