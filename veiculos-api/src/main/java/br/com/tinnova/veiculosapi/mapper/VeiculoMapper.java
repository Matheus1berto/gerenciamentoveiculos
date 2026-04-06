package br.com.tinnova.veiculosapi.mapper;

import br.com.tinnova.veiculosapi.domain.entity.Veiculo;
import br.com.tinnova.veiculosapi.dto.request.VeiculoRequest;
import br.com.tinnova.veiculosapi.dto.response.VeiculoResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface VeiculoMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "ativo", ignore = true)
    @Mapping(target = "precoUsd", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    Veiculo toEntity(VeiculoRequest request);

    @Mapping(target = "precoBrl", ignore = true)
    VeiculoResponse toResponse(Veiculo veiculo);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "ativo", ignore = true)
    @Mapping(target = "precoUsd", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    void updateFromRequest(VeiculoRequest request, @MappingTarget Veiculo veiculo);
}
