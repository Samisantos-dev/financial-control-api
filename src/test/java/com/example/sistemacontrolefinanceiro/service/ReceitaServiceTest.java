package com.example.sistemacontrolefinanceiro.service;

import com.example.sistemacontrolefinanceiro.model.Receita;
import com.example.sistemacontrolefinanceiro.model.Usuario;
import com.example.sistemacontrolefinanceiro.repository.ReceitaRepository;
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
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ReceitaServiceTest {

    private final ReceitaRepository receitaRepository = mock(ReceitaRepository.class);
    private final UsuarioRepository usuarioRepository = mock(UsuarioRepository.class);
    private final ReceitaService receitaService =
            new ReceitaService(receitaRepository, usuarioRepository);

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
    void listaECalculaTotalSomenteParaUsuarioAutenticado() {
        when(receitaRepository.findByUsuarioId(5L)).thenReturn(List.of(new Receita()));
        when(receitaRepository.somarValoresPorUsuarioId(5L))
                .thenReturn(new BigDecimal("125.50"));

        assertEquals(1, receitaService.listarReceitas(5L).size());
        assertEquals(new BigDecimal("125.50"), receitaService.calcularTotalReceitas(5L));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> receitaService.listarReceitas(6L));
        assertEquals(HttpStatus.FORBIDDEN, exception.getStatusCode());
        verify(receitaRepository, never()).findByUsuarioId(6L);
    }

    @Test
    void calculaTotalDeReceitasNoMesInformado() {
        YearMonth mes = YearMonth.of(2026, 12);
        when(receitaRepository.somarValoresPorUsuarioIdNoPeriodo(
                5L, LocalDate.of(2026, 12, 1), LocalDate.of(2027, 1, 1)))
                .thenReturn(new BigDecimal("300.00"));

        assertEquals(new BigDecimal("300.00"), receitaService.calcularTotalReceitasNoMes(5L, mes));
    }

    @Test
    void removeSomenteReceitaDoUsuarioAutenticado() {
        Receita receita = new Receita();
        receita.setId(12L);
        when(receitaRepository.findByIdAndUsuarioId(12L, 5L))
                .thenReturn(Optional.of(receita));

        receitaService.removerReceita(12L);

        verify(receitaRepository).delete(receita);
    }
}
