package br.com.tinnova.veiculosapi.service;

import br.com.tinnova.veiculosapi.domain.entity.Veiculo;
import br.com.tinnova.veiculosapi.domain.repository.VeiculoRepository;
import br.com.tinnova.veiculosapi.domain.repository.VeiculoSpecification;
import br.com.tinnova.veiculosapi.dto.request.VeiculoPatchRequest;
import br.com.tinnova.veiculosapi.dto.request.VeiculoRequest;
import br.com.tinnova.veiculosapi.dto.request.VeiculoFiltro;
import br.com.tinnova.veiculosapi.dto.response.RelatorioMarcaResponse;
import br.com.tinnova.veiculosapi.dto.response.VeiculoResponse;
import br.com.tinnova.veiculosapi.exception.PlacaDuplicadaException;
import br.com.tinnova.veiculosapi.exception.VeiculoNotFoundException;
import br.com.tinnova.veiculosapi.mapper.VeiculoMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class VeiculoService {

    private final VeiculoRepository veiculoRepository;
    private final VeiculoMapper veiculoMapper;
    private final CotacaoService cotacaoService;

    private VeiculoResponse enrichWithBrl(VeiculoResponse response) {
        BigDecimal brl = cotacaoService.convertUsdToBrl(response.getPrecoUsd());
        return new VeiculoResponse(
                response.getId(),
                response.getMarca(),
                response.getModelo(),
                response.getAno(),
                response.getCor(),
                response.getPlaca(),
                response.getPrecoUsd(),
                brl,
                response.getCreatedAt(),
                response.getUpdatedAt()
        );
    }

    @Transactional(readOnly = true)
    public Page<VeiculoResponse> findAll(Pageable pageable) {
        return veiculoRepository.findAllByAtivoTrue(pageable)
                .map(veiculoMapper::toResponse)
                .map(this::enrichWithBrl);
    }

    @Transactional(readOnly = true)
    public Page<VeiculoResponse> findByFilters(VeiculoFiltro filtro, Pageable pageable) {
        BigDecimal minUsd = filtro.getMinPrecoBrl() != null ? cotacaoService.convertBrlToUsd(filtro.getMinPrecoBrl()) : null;
        BigDecimal maxUsd = filtro.getMaxPrecoBrl() != null ? cotacaoService.convertBrlToUsd(filtro.getMaxPrecoBrl()) : null;

        Specification<Veiculo> spec = VeiculoSpecification.combineFilters(
                filtro.getMarca(), filtro.getAno(), filtro.getCor(), minUsd, maxUsd
        );

        return veiculoRepository.findAll(spec, pageable)
                .map(veiculoMapper::toResponse)
                .map(this::enrichWithBrl);
    }

    @Transactional(readOnly = true)
    public VeiculoResponse findById(UUID id) {
        return veiculoRepository.findById(id)
                .map(veiculoMapper::toResponse)
                .map(this::enrichWithBrl)
                .orElseThrow(() -> new VeiculoNotFoundException(id));
    }

    public VeiculoResponse create(VeiculoRequest request) {
        if (veiculoRepository.existsByPlacaAndAtivoTrue(request.getPlaca())) {
            throw new PlacaDuplicadaException(request.getPlaca());
        }

        Veiculo veiculo = veiculoMapper.toEntity(request);
        veiculo.setPrecoUsd(cotacaoService.convertBrlToUsd(request.getPrecoBrl()));

        Veiculo saved = veiculoRepository.save(veiculo);
        return enrichWithBrl(veiculoMapper.toResponse(saved));
    }

    public VeiculoResponse update(UUID id, VeiculoRequest request) {
        Veiculo veiculo = veiculoRepository.findById(id)
                .orElseThrow(() -> new VeiculoNotFoundException(id));

        if (veiculoRepository.existsByPlacaAndIdNotAndAtivoTrue(request.getPlaca(), id)) {
            throw new PlacaDuplicadaException(request.getPlaca());
        }

        veiculoMapper.updateFromRequest(request, veiculo);
        veiculo.setPrecoUsd(cotacaoService.convertBrlToUsd(request.getPrecoBrl()));

        Veiculo saved = veiculoRepository.save(veiculo);
        return enrichWithBrl(veiculoMapper.toResponse(saved));
    }

    public VeiculoResponse patch(UUID id, VeiculoPatchRequest request) {
        Veiculo veiculo = veiculoRepository.findById(id)
                .orElseThrow(() -> new VeiculoNotFoundException(id));

        applyPatch(veiculo, request, id);

        Veiculo saved = veiculoRepository.save(veiculo);
        return enrichWithBrl(veiculoMapper.toResponse(saved));
    }

    @Transactional
    public void delete(UUID id) {
        Veiculo veiculo = veiculoRepository.findById(id)
                .orElseThrow(() -> new VeiculoNotFoundException(id));

        veiculo.softDelete();
        veiculoRepository.save(veiculo);
    }

    @Transactional(readOnly = true)
    public List<RelatorioMarcaResponse> relatorioMarca() {
        return veiculoRepository.countByMarca().stream()
                .map(p -> new RelatorioMarcaResponse(p.getMarca(), p.getQuantidade()))
                .collect(Collectors.toList());
    }

    private void applyPatch(Veiculo veiculo, VeiculoPatchRequest request, UUID id) {
        if (request.getMarca() != null) {
            veiculo.setMarca(request.getMarca());
        }
        if (request.getModelo() != null) {
            veiculo.setModelo(request.getModelo());
        }
        if (request.getAno() != null) {
            veiculo.setAno(request.getAno());
        }
        if (request.getCor() != null) {
            veiculo.setCor(request.getCor());
        }
        if (request.getPlaca() != null) {
            validatePlateUniqueness(request.getPlaca(), id);
            veiculo.setPlaca(request.getPlaca());
        }
        if (request.getPrecoBrl() != null) {
            veiculo.setPrecoUsd(cotacaoService.convertBrlToUsd(request.getPrecoBrl()));
        }
    }

    private void validatePlateUniqueness(String placa, UUID id) {
        if (veiculoRepository.existsByPlacaAndIdNotAndAtivoTrue(placa, id)) {
            throw new PlacaDuplicadaException(placa);
        }
    }
}
