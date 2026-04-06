package br.com.tinnova.veiculosapi.service;

import br.com.tinnova.veiculosapi.domain.entity.Veiculo;
import br.com.tinnova.veiculosapi.domain.repository.VeiculoRepository;
import br.com.tinnova.veiculosapi.dto.request.VeiculoPatchRequest;
import br.com.tinnova.veiculosapi.dto.request.VeiculoRequest;
import br.com.tinnova.veiculosapi.dto.request.VeiculoFiltro;
import br.com.tinnova.veiculosapi.dto.response.VeiculoResponse;
import br.com.tinnova.veiculosapi.exception.PlacaDuplicadaException;
import br.com.tinnova.veiculosapi.exception.VeiculoNotFoundException;
import br.com.tinnova.veiculosapi.mapper.VeiculoMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class VeiculoServiceTest {

    @Mock
    private VeiculoRepository veiculoRepository;

    @Mock
    private VeiculoMapper veiculoMapper;

    @Mock
    private CotacaoService cotacaoService;

    @InjectMocks
    private VeiculoService veiculoService;

    private UUID veiculoId;
    private Veiculo veiculo;
    private VeiculoRequest veiculoRequest;
    private VeiculoResponse veiculoResponse;

    @BeforeEach
    void setUp() {
        veiculoId = UUID.randomUUID();
        veiculo = buildVeiculo();
        veiculoRequest = buildVeiculoRequest();
        veiculoResponse = buildVeiculoResponse();
    }

    private VeiculoRequest buildVeiculoRequest() {
        VeiculoRequest request = new VeiculoRequest();
        request.setMarca("Toyota");
        request.setModelo("Corolla");
        request.setAno(2020);
        request.setCor("Prata");
        request.setPlaca("ABC1D23");
        request.setPrecoBrl(new BigDecimal("100000"));
        return request;
    }

    private Veiculo buildVeiculo() {
        Veiculo v = new Veiculo();
        v.setId(veiculoId);
        v.setMarca("Toyota");
        v.setModelo("Corolla");
        v.setAno(2020);
        v.setCor("Prata");
        v.setPlaca("ABC1D23");
        v.setPrecoUsd(new BigDecimal("20000.0000"));
        v.setAtivo(true);
        v.setCreatedAt(LocalDateTime.now());
        v.setUpdatedAt(LocalDateTime.now());
        return v;
    }

    private VeiculoResponse buildVeiculoResponse() {
        VeiculoResponse response = new VeiculoResponse();
        response.setId(veiculoId);
        response.setMarca("Toyota");
        response.setModelo("Corolla");
        response.setAno(2020);
        response.setCor("Prata");
        response.setPlaca("ABC1D23");
        response.setPrecoUsd(new BigDecimal("20000.0000"));
        response.setPrecoBrl(null);
        response.setCreatedAt(LocalDateTime.now());
        response.setUpdatedAt(LocalDateTime.now());
        return response;
    }

    @Test
    @DisplayName("create deve lançar PlacaDuplicadaException quando placa já existe")
    void create_deveLancarPlacaDuplicadaException_quandoPlacaJaExiste() {
        when(veiculoRepository.existsByPlacaAndAtivoTrue("ABC1D23")).thenReturn(true);

        assertThrows(PlacaDuplicadaException.class, () -> veiculoService.create(veiculoRequest));

        verify(veiculoRepository).existsByPlacaAndAtivoTrue("ABC1D23");
        verify(veiculoRepository, never()).save(any());
    }

    @Test
    @DisplayName("create deve converter preço para USD e retornar veículo enriquecido")
    void create_deveConverterPrecoParaUsd_eRetornarVeiculoEnriquecido() {
        when(veiculoRepository.existsByPlacaAndAtivoTrue("ABC1D23")).thenReturn(false);
        when(cotacaoService.convertBrlToUsd(new BigDecimal("100000"))).thenReturn(new BigDecimal("20000.0000"));
        when(cotacaoService.convertUsdToBrl(any())).thenReturn(new BigDecimal("100000.00"));
        when(veiculoMapper.toEntity(any())).thenReturn(veiculo);
        when(veiculoRepository.save(any())).thenReturn(veiculo);
        when(veiculoMapper.toResponse(any())).thenReturn(veiculoResponse);

        VeiculoResponse result = veiculoService.create(veiculoRequest);

        assertNotNull(result);
        verify(cotacaoService).convertBrlToUsd(any());
        verify(veiculoRepository).save(any());
    }

    @Test
    @DisplayName("findById deve lançar VeiculoNotFoundException quando não encontrado")
    void findById_deveLancarVeiculoNotFoundException_quandoNaoEncontrado() {
        when(veiculoRepository.findById(any())).thenReturn(Optional.empty());

        assertThrows(VeiculoNotFoundException.class, () -> veiculoService.findById(UUID.randomUUID()));

        verify(veiculoRepository).findById(any());
    }

    @Test
    @DisplayName("update deve lançar PlacaDuplicadaException quando outro veículo tem mesma placa")
    void update_deveLancarPlacaDuplicadaException_quandoOutroVeiculoTemMesmaPlaca() {
        UUID id = UUID.randomUUID();
        when(veiculoRepository.findById(id)).thenReturn(Optional.of(veiculo));
        when(veiculoRepository.existsByPlacaAndIdNotAndAtivoTrue("ABC1D23", id)).thenReturn(true);

        assertThrows(PlacaDuplicadaException.class, () -> veiculoService.update(id, veiculoRequest));

        verify(veiculoRepository).findById(id);
        verify(veiculoRepository).existsByPlacaAndIdNotAndAtivoTrue("ABC1D23", id);
        verify(veiculoRepository, never()).save(any());
    }

    @Test
    @DisplayName("delete deve fazer soft delete e não excluir fisicamente")
    void delete_deveFazerSoftDelete_naoExcluirFisicamente() {
        UUID id = veiculo.getId();
        when(veiculoRepository.findById(id)).thenReturn(Optional.of(veiculo));

        veiculoService.delete(id);

        assertFalse(veiculo.isAtivo());
        verify(veiculoRepository).save(veiculo);
        verify(veiculoRepository, never()).delete(any());
    }

    @Test
    @DisplayName("patch deve atualizar somente os campos não nulos")
    void patch_deveAtualizarSomenteOsCamposNaoNulos() {
        when(veiculoRepository.findById(any())).thenReturn(Optional.of(veiculo));
        when(veiculoRepository.save(any())).thenReturn(veiculo);
        when(veiculoMapper.toResponse(any())).thenReturn(veiculoResponse);
        when(cotacaoService.convertUsdToBrl(any())).thenReturn(BigDecimal.TEN);

        VeiculoPatchRequest patch = new VeiculoPatchRequest();
        patch.setMarca("Honda");

        veiculoService.patch(veiculo.getId(), patch);

        assertEquals("Honda", veiculo.getMarca());
        assertEquals("Corolla", veiculo.getModelo());
    }

    @Test
    @DisplayName("findByFilters deve aplicar filtros combinados e converter faixa de preço")
    void findByFilters_deveAplicarFiltrosCombinados() {
        Pageable pageable = PageRequest.of(0, 20);
        Page<Veiculo> veiculosPage = new PageImpl<>(List.of(veiculo));

        when(cotacaoService.convertBrlToUsd(new BigDecimal("100000"))).thenReturn(new BigDecimal("20000.0000"));
        when(cotacaoService.convertBrlToUsd(new BigDecimal("150000"))).thenReturn(new BigDecimal("30000.0000"));
        when(veiculoRepository.findAll(any(Specification.class), eq(pageable))).thenReturn(veiculosPage);
        when(veiculoMapper.toResponse(veiculo)).thenReturn(veiculoResponse);
        when(cotacaoService.convertUsdToBrl(new BigDecimal("20000.0000"))).thenReturn(new BigDecimal("100000.00"));

        VeiculoFiltro filtro = new VeiculoFiltro("toy", 2020, "pra", new BigDecimal("100000"), new BigDecimal("150000"));
        Page<VeiculoResponse> result = veiculoService.findByFilters(filtro, pageable);

        assertEquals(1, result.getTotalElements());
        assertEquals("Toyota", result.getContent().get(0).getMarca());
        verify(cotacaoService).convertBrlToUsd(new BigDecimal("100000"));
        verify(cotacaoService).convertBrlToUsd(new BigDecimal("150000"));
        verify(veiculoRepository).findAll(any(Specification.class), eq(pageable));
    }

    @Test
    @DisplayName("findByFilters sem faixa de preço não deve converter BRL para USD")
    void findByFilters_semPrecoNaoDeveConverterFaixa() {
        Pageable pageable = PageRequest.of(0, 20);
        Page<Veiculo> veiculosPage = new PageImpl<>(List.of(veiculo));

        when(veiculoRepository.findAll(any(Specification.class), eq(pageable))).thenReturn(veiculosPage);
        when(veiculoMapper.toResponse(veiculo)).thenReturn(veiculoResponse);
        when(cotacaoService.convertUsdToBrl(new BigDecimal("20000.0000"))).thenReturn(new BigDecimal("100000.00"));

        VeiculoFiltro filtro = new VeiculoFiltro("toy", 2020, "prata", null, null);
        Page<VeiculoResponse> result = veiculoService.findByFilters(filtro, pageable);

        assertEquals(1, result.getTotalElements());
        verify(cotacaoService, never()).convertBrlToUsd(any());
    }

    @Test
    @DisplayName("patch deve lançar PlacaDuplicadaException quando placa já existe em outro veículo")
    void patch_deveLancarPlacaDuplicada_quandoPlacaDuplicada() {
        UUID id = veiculo.getId();
        VeiculoPatchRequest patch = new VeiculoPatchRequest();
        patch.setPlaca("ZZZ1Z11");

        when(veiculoRepository.findById(id)).thenReturn(Optional.of(veiculo));
        when(veiculoRepository.existsByPlacaAndIdNotAndAtivoTrue("ZZZ1Z11", id)).thenReturn(true);

        assertThrows(PlacaDuplicadaException.class, () -> veiculoService.patch(id, patch));
        verify(veiculoRepository, never()).save(any());
    }

    @Test
    @DisplayName("update deve falhar quando veículo não existe")
    void update_deveFalhar_quandoVeiculoNaoExiste() {
        UUID id = UUID.randomUUID();
        when(veiculoRepository.findById(id)).thenReturn(Optional.empty());

        assertThrows(VeiculoNotFoundException.class, () -> veiculoService.update(id, veiculoRequest));
        verify(veiculoRepository, never()).save(any());
    }

    @Test
    @DisplayName("patch deve falhar quando veículo não existe")
    void patch_deveFalhar_quandoVeiculoNaoExiste() {
        UUID id = UUID.randomUUID();
        VeiculoPatchRequest patch = new VeiculoPatchRequest();
        patch.setCor("Azul");
        when(veiculoRepository.findById(id)).thenReturn(Optional.empty());

        assertThrows(VeiculoNotFoundException.class, () -> veiculoService.patch(id, patch));
        verify(veiculoRepository, never()).save(any());
    }
}
