package br.com.tinnova.veiculosapi.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class VeiculoResponse {
    private UUID id;
    private String marca;
    private String modelo;
    private Integer ano;
    private String cor;
    private String placa;
    private BigDecimal precoUsd;
    private BigDecimal precoBrl;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
