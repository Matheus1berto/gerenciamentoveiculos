package br.com.tinnova.veiculosapi.mapper;

import br.com.tinnova.veiculosapi.domain.entity.Veiculo;
import br.com.tinnova.veiculosapi.dto.request.VeiculoRequest;
import br.com.tinnova.veiculosapi.dto.response.VeiculoResponse;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-04-06T00:52:14-0300",
    comments = "version: 1.5.5.Final, compiler: javac, environment: Java 11.0.25 (Oracle Corporation)"
)
@Component
public class VeiculoMapperImpl implements VeiculoMapper {

    @Override
    public Veiculo toEntity(VeiculoRequest request) {
        if ( request == null ) {
            return null;
        }

        Veiculo.VeiculoBuilder veiculo = Veiculo.builder();

        veiculo.marca( request.getMarca() );
        veiculo.modelo( request.getModelo() );
        veiculo.ano( request.getAno() );
        veiculo.cor( request.getCor() );
        veiculo.placa( request.getPlaca() );

        return veiculo.build();
    }

    @Override
    public VeiculoResponse toResponse(Veiculo veiculo) {
        if ( veiculo == null ) {
            return null;
        }

        VeiculoResponse veiculoResponse = new VeiculoResponse();

        veiculoResponse.setId( veiculo.getId() );
        veiculoResponse.setMarca( veiculo.getMarca() );
        veiculoResponse.setModelo( veiculo.getModelo() );
        veiculoResponse.setAno( veiculo.getAno() );
        veiculoResponse.setCor( veiculo.getCor() );
        veiculoResponse.setPlaca( veiculo.getPlaca() );
        veiculoResponse.setPrecoUsd( veiculo.getPrecoUsd() );
        veiculoResponse.setCreatedAt( veiculo.getCreatedAt() );
        veiculoResponse.setUpdatedAt( veiculo.getUpdatedAt() );

        return veiculoResponse;
    }

    @Override
    public void updateFromRequest(VeiculoRequest request, Veiculo veiculo) {
        if ( request == null ) {
            return;
        }

        veiculo.setMarca( request.getMarca() );
        veiculo.setModelo( request.getModelo() );
        veiculo.setAno( request.getAno() );
        veiculo.setCor( request.getCor() );
        veiculo.setPlaca( request.getPlaca() );
    }
}
