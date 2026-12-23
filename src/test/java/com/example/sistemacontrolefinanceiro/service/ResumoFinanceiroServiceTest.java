package com.example.sistemacontrolefinanceiro.service;

import com.example.sistemacontrolefinanceiro.dto.responseDTO.FinanceiroResponseDTO;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.YearMonth;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ResumoFinanceiroServiceTest {

    private final DespesaService despesaService = mock(DespesaService.class);
    private final ReceitaService receitaService = mock(ReceitaService.class);
    private final ResumoFinanceiroService resumoService =
            new ResumoFinanceiroService(despesaService, receitaService);

    @Test
    void calculaSaldoEPercentualNoBackend() {
        YearMonth mes = YearMonth.of(2026, 12);
        when(receitaService.calcularTotalReceitas(5L)).thenReturn(new BigDecimal("1000.00"));
        when(despesaService.calcularTotalDespesas(5L)).thenReturn(new BigDecimal("500.00"));
        when(receitaService.calcularTotalReceitasNoMes(5L, mes)).thenReturn(new BigDecimal("300.00"));
        when(despesaService.calcularTotalDespesasNoMes(5L, mes)).thenReturn(new BigDecimal("125.50"));

        FinanceiroResponseDTO resumo = resumoService.obterResumo(5L, mes);

        assertEquals(new BigDecimal("500.00"), resumo.saldoAtual());
        assertEquals(new BigDecimal("300.00"), resumo.receitasMes());
        assertEquals(new BigDecimal("125.50"), resumo.despesasMes());
        assertEquals(new BigDecimal("50.00"), resumo.percentualDespesasReceitas());
    }
}
