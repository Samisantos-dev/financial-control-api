package com.example.sistemacontrolefinanceiro.service;

import com.example.sistemacontrolefinanceiro.enums.StatusPagamentoEnum;
import com.example.sistemacontrolefinanceiro.model.Despesa;
import com.example.sistemacontrolefinanceiro.model.Usuario;
import com.example.sistemacontrolefinanceiro.repository.DespesaRepository;
import com.example.sistemacontrolefinanceiro.repository.UsuarioRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class DespesaServiceTest {

    private final DespesaRepository despesaRepository = mock(DespesaRepository.class);
    private final UsuarioRepository usuarioRepository = mock(UsuarioRepository.class);
    private final DespesaService despesaService =
            new DespesaService(despesaRepository, usuarioRepository);

    @BeforeEach
    void autenticarUsuario() {
        Usuario usuario = new Usuario();
        usuario.setId(5L);
        usuario.setEmail("maria@example.com");
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("maria@example.com", null, List.of()));
        when(usuarioRepository.findByEmail("maria@example.com"))
                .thenReturn(Optional.of(usuario));
        when(despesaRepository.save(any(Despesa.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
    }

    @AfterEach
    void limparContextoDeSeguranca() {
        SecurityContextHolder.clearContext();
    }

    @ParameterizedTest
    @EnumSource(StatusPagamentoEnum.class)
    void salvaDespesaComStatusSelecionadoSemDataVencimento(StatusPagamentoEnum status) {
        Despesa despesa = new Despesa();
        despesa.setStatusPagamentoEnum(status);

        Despesa salva = despesaService.salvarDespesa(despesa);

        assertNull(salva.getDataVencimento());
        assertEquals(status, salva.getStatusPagamentoEnum());
    }

    @Test
    void calculaTotalDeDespesasNoMesInformado() {
        YearMonth mes = YearMonth.of(2026, 12);
        when(despesaRepository.somarValoresPorUsuarioIdNoPeriodo(
                5L, LocalDate.of(2026, 12, 1), LocalDate.of(2027, 1, 1)))
                .thenReturn(new BigDecimal("125.50"));

        assertEquals(new BigDecimal("125.50"), despesaService.calcularTotalDespesasNoMes(5L, mes));

        verify(despesaRepository).somarValoresPorUsuarioIdNoPeriodo(
                5L, LocalDate.of(2026, 12, 1), LocalDate.of(2027, 1, 1));
    }
}
