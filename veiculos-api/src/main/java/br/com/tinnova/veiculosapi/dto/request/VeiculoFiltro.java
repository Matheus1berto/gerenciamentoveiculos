package br.com.tinnova.veiculosapi.dto.request;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class VeiculoFiltro {
    private String marca;
    private Integer ano;
    private String cor;
    private BigDecimal minPrecoBrl;
    private BigDecimal maxPrecoBrl;

    public boolean isEmpty() {
        return marca == null && ano == null && cor == null && minPrecoBrl == null && maxPrecoBrl == null;
    }
}
