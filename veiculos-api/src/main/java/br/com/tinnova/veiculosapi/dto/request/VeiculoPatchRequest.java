package br.com.tinnova.veiculosapi.dto.request;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.Pattern;
import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class VeiculoPatchRequest {
    private String marca;

    private String modelo;

    @Min(value = 1886, message = "Ano deve ser maior ou igual a 1886")
    @Max(value = 2100, message = "Ano deve ser menor ou igual a 2100")
    private Integer ano;

    private String cor;

    @Pattern(regexp = "^[A-Z]{3}[0-9][A-Z0-9][0-9]{2}$", message = "Placa inválida. Use formato Mercosul ou antigo")
    private String placa;

    @DecimalMin(value = "0.01", message = "Preço deve ser maior que zero")
    private BigDecimal precoBrl;
}
