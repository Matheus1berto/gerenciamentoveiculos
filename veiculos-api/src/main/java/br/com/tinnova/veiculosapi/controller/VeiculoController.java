package br.com.tinnova.veiculosapi.controller;

import br.com.tinnova.veiculosapi.dto.request.VeiculoPatchRequest;
import br.com.tinnova.veiculosapi.dto.request.VeiculoRequest;
import br.com.tinnova.veiculosapi.dto.request.VeiculoFiltro;
import br.com.tinnova.veiculosapi.dto.response.RelatorioMarcaResponse;
import br.com.tinnova.veiculosapi.dto.response.VeiculoResponse;
import br.com.tinnova.veiculosapi.service.VeiculoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.util.UriComponentsBuilder;

import javax.validation.Valid;
import java.math.BigDecimal;
import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/veiculos")
@Tag(name = "Veículos")
@SecurityRequirement(name = "bearerAuth")
@RequiredArgsConstructor
public class VeiculoController {

    private final VeiculoService veiculoService;

    @GetMapping
    @Operation(summary = "Listar veículos com filtros opcionais")
    public ResponseEntity<Page<VeiculoResponse>> getVeiculos(
            @RequestParam(required = false) String marca,
            @RequestParam(required = false) Integer ano,
            @RequestParam(required = false) String cor,
            @RequestParam(required = false) BigDecimal minPreco,
            @RequestParam(required = false) BigDecimal maxPreco,
            @PageableDefault(size = 20, sort = "marca") Pageable pageable) {

        Page<VeiculoResponse> page;
        VeiculoFiltro filtro = new VeiculoFiltro(marca, ano, cor, minPreco, maxPreco);
        if (filtro.isEmpty()) {
            page = veiculoService.findAll(pageable);
        } else {
            page = veiculoService.findByFilters(filtro, pageable);
        }
        return ResponseEntity.ok(page);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar veículo por ID")
    public ResponseEntity<VeiculoResponse> getVeiculoById(@PathVariable UUID id) {
        return ResponseEntity.ok(veiculoService.findById(id));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Cadastrar novo veículo")
    public ResponseEntity<VeiculoResponse> createVeiculo(
            @Valid @RequestBody VeiculoRequest request,
            UriComponentsBuilder uriBuilder) {

        VeiculoResponse response = veiculoService.create(request);
        URI uri = uriBuilder.path("/veiculos/{id}").buildAndExpand(response.getId()).toUri();
        return ResponseEntity.created(uri).body(response);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Atualizar veículo completamente")
    public ResponseEntity<VeiculoResponse> updateVeiculo(
            @PathVariable UUID id,
            @Valid @RequestBody VeiculoRequest request) {

        return ResponseEntity.ok(veiculoService.update(id, request));
    }

    @PatchMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Atualizar veículo parcialmente")
    public ResponseEntity<VeiculoResponse> patchVeiculo(
            @PathVariable UUID id,
            @Valid @RequestBody VeiculoPatchRequest request) {

        return ResponseEntity.ok(veiculoService.patch(id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Excluir veículo (soft delete)")
    public ResponseEntity<Void> deleteVeiculo(@PathVariable UUID id) {
        veiculoService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/relatorios/por-marca")
    @Operation(summary = "Relatório de veículos agrupados por marca")
    public ResponseEntity<List<RelatorioMarcaResponse>> relatorioMarca() {
        return ResponseEntity.ok(veiculoService.relatorioMarca());
    }
}
