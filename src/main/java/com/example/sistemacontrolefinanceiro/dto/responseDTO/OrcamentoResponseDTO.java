package com.example.sistemacontrolefinanceiro.dto.responseDTO;

import com.example.sistemacontrolefinanceiro.enums.CategoriaEnum;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class OrcamentoResponseDTO {

    private Long id;
    private CategoriaEnum categoriaEnum;
    private BigDecimal valorLimite;
    private String mes;
    private BigDecimal valorGasto;
    private BigDecimal valorDisponivel;
    private BigDecimal percentualUtilizado;
}
