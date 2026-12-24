package com.example.sistemacontrolefinanceiro.dto.requestDTO;

import com.example.sistemacontrolefinanceiro.enums.CategoriaEnum;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class OrcamentoRequestDTO {

    @NotNull
    private CategoriaEnum categoriaEnum;

    @NotNull
    @DecimalMin(value = "0.0", inclusive = false)
    private BigDecimal valorLimite;

    @NotNull
    @Pattern(regexp = "\\d{4}-(0[1-9]|1[0-2])", message = "deve estar no formato YYYY-MM")
    private String mes;
}
