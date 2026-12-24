package com.example.sistemacontrolefinanceiro.service;

import com.example.sistemacontrolefinanceiro.dto.requestDTO.OrcamentoRequestDTO;
import com.example.sistemacontrolefinanceiro.enums.CategoriaEnum;
import com.example.sistemacontrolefinanceiro.model.Orcamento;
import com.example.sistemacontrolefinanceiro.model.Usuario;
import com.example.sistemacontrolefinanceiro.repository.DespesaRepository;
import com.example.sistemacontrolefinanceiro.repository.OrcamentoRepository;
import com.example.sistemacontrolefinanceiro.repository.UsuarioRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class OrcamentoServiceTest {

    private final OrcamentoRepository orcamentoRepository = mock(OrcamentoRepository.class);
    private final DespesaRepository despesaRepository = mock(DespesaRepository.class);
    private final UsuarioRepository usuarioRepository = mock(UsuarioRepository.class);
    private final OrcamentoService orcamentoService =
            new OrcamentoService(orcamentoRepository, despesaRepository, usuarioRepository);

    @BeforeEach
    void autenticarUsuario() {
        Usuario usuario = new Usuario();
        usuario.setId(5L);
        usuario.setEmail("maria@example.com");
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("maria@example.com", null, List.of()));
        when(usuarioRepository.findByEmail("maria@example.com"))
                .thenReturn(Optional.of(usuario));
    }

    @AfterEach
    void limparContextoDeSeguranca() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void criaOrcamentoDoUsuarioAutenticadoComGastoDoMes() {
        OrcamentoRequestDTO request = new OrcamentoRequestDTO();
        request.setCategoriaEnum(CategoriaEnum.ALIMENTACAO);
        request.setValorLimite(new BigDecimal("500.00"));
        request.setMes("2026-12");
        when(orcamentoRepository.saveAndFlush(any(Orcamento.class))).thenAnswer(invocation -> {
            Orcamento orcamento = invocation.getArgument(0);
            orcamento.setId(10L);
            return orcamento;
        });
        when(despesaRepository.somarValoresPorUsuarioCategoriaNoPeriodo(
                5L, CategoriaEnum.ALIMENTACAO,
                LocalDate.of(2026, 12, 1), LocalDate.of(2027, 1, 1)))
                .thenReturn(new BigDecimal("125.50"));

        var response = orcamentoService.criarOrcamento(request);

        assertEquals(10L, response.getId());
        assertEquals(new BigDecimal("125.50"), response.getValorGasto());
        assertEquals(new BigDecimal("374.50"), response.getValorDisponivel());
        assertEquals(new BigDecimal("25.10"), response.getPercentualUtilizado());
        verify(orcamentoRepository).existsByUsuarioIdAndCategoriaEnumAndMes(
                5L, CategoriaEnum.ALIMENTACAO, "2026-12");
    }

    @Test
    void listaOrcamentosApenasDoUsuarioAutenticado() {
        Orcamento orcamento = new Orcamento();
        orcamento.setId(10L);
        orcamento.setCategoriaEnum(CategoriaEnum.ALIMENTACAO);
        orcamento.setValorLimite(new BigDecimal("500.00"));
        orcamento.setMes("2026-12");
        Usuario usuario = new Usuario();
        usuario.setId(5L);
        orcamento.setUsuario(usuario);
        when(orcamentoRepository.findByUsuarioIdAndMesOrderByCategoriaEnumAsc(5L, "2026-12"))
                .thenReturn(List.of(orcamento));
        when(despesaRepository.somarValoresPorUsuarioCategoriaNoPeriodo(
                5L, CategoriaEnum.ALIMENTACAO,
                LocalDate.of(2026, 12, 1), LocalDate.of(2027, 1, 1)))
                .thenReturn(BigDecimal.ZERO);

        var response = orcamentoService.listarOrcamentos(YearMonth.of(2026, 12));

        assertEquals(1, response.size());
        assertEquals(BigDecimal.ZERO, response.getFirst().getValorGasto());
        verify(orcamentoRepository).findByUsuarioIdAndMesOrderByCategoriaEnumAsc(5L, "2026-12");
    }

    @Test
    void naoCriaOrcamentoDuplicadoParaCategoriaEMes() {
        OrcamentoRequestDTO request = new OrcamentoRequestDTO();
        request.setCategoriaEnum(CategoriaEnum.ALIMENTACAO);
        request.setValorLimite(new BigDecimal("500.00"));
        request.setMes("2026-12");
        when(orcamentoRepository.existsByUsuarioIdAndCategoriaEnumAndMes(
                5L, CategoriaEnum.ALIMENTACAO, "2026-12")).thenReturn(true);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> orcamentoService.criarOrcamento(request));

        assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());
        verify(orcamentoRepository, never()).saveAndFlush(any(Orcamento.class));
    }

    @Test
    void removeOrcamentoDoUsuarioAutenticado() {
        Orcamento orcamento = new Orcamento();
        orcamento.setId(10L);
        when(orcamentoRepository.findByIdAndUsuarioId(10L, 5L))
                .thenReturn(Optional.of(orcamento));

        Orcamento request = new Orcamento();
        request.setId(10L);
        orcamentoService.removerOrcamento(request);

        verify(orcamentoRepository).delete(orcamento);
    }

    @Test
    void naoRemoveOrcamentoQueNaoPertenceAoUsuarioAutenticado() {
        when(orcamentoRepository.findByIdAndUsuarioId(10L, 5L))
                .thenReturn(Optional.empty());

        Orcamento request = new Orcamento();
        request.setId(10L);
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> orcamentoService.removerOrcamento(request));

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
        verify(orcamentoRepository, never()).delete(any(Orcamento.class));
    }
}
