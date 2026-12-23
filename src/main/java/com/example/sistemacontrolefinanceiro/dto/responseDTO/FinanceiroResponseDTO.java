package com.example.sistemacontrolefinanceiro.dto.responseDTO;

import java.math.BigDecimal;

public record FinanceiroResponseDTO(
        BigDecimal saldoAtual,
        BigDecimal receitasMes,
        BigDecimal despesasMes,
        BigDecimal percentualDespesasReceitas) {
}
