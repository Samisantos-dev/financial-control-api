package com.example.sistemacontrolefinanceiro.service;

import com.example.sistemacontrolefinanceiro.dto.responseDTO.FinanceiroResponseDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.YearMonth;

@RequiredArgsConstructor
@Service
public class ResumoFinanceiroService {

    private final DespesaService despesaService;
    private final ReceitaService receitaService;

    @Transactional(readOnly = true)
    public FinanceiroResponseDTO obterResumo(Long usuarioId, YearMonth mes) {
        if (mes == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Mês é obrigatório");
        }

        BigDecimal receitasTotais = receitaService.calcularTotalReceitas(usuarioId);
        BigDecimal despesasTotais = despesaService.calcularTotalDespesas(usuarioId);
        BigDecimal receitasMes = receitaService.calcularTotalReceitasNoMes(usuarioId, mes);
        BigDecimal despesasMes = despesaService.calcularTotalDespesasNoMes(usuarioId, mes);
        BigDecimal percentualDespesasReceitas = receitasTotais.signum() == 0
                ? (despesasTotais.signum() > 0 ? BigDecimal.valueOf(100) : BigDecimal.ZERO)
                : despesasTotais.multiply(BigDecimal.valueOf(100))
                        .divide(receitasTotais, 2, RoundingMode.HALF_UP)
                        .min(BigDecimal.valueOf(100));

        return new FinanceiroResponseDTO(
                receitasTotais.subtract(despesasTotais),
                receitasMes,
                despesasMes,
                percentualDespesasReceitas);
    }
}
