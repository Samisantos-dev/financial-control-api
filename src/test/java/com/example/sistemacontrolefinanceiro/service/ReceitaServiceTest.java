package com.example.sistemacontrolefinanceiro.service;

import com.example.sistemacontrolefinanceiro.model.Receita;
import com.example.sistemacontrolefinanceiro.model.Usuario;
import com.example.sistemacontrolefinanceiro.repository.ReceitaRepository;
import com.example.sistemacontrolefinanceiro.repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

class ReceitaServiceTest {

    private ReceitaRepository receitaRepository;
    private UsuarioService usuarioService;
    private UsuarioRepository usuarioRepository;
    private ReceitaService receitaService;

    @BeforeEach
    void setUp() {
        receitaRepository = mock(ReceitaRepository.class);
        usuarioService = mock(UsuarioService.class);
        usuarioRepository = mock(UsuarioRepository.class);
        receitaService = new ReceitaService(receitaRepository, usuarioService, usuarioRepository);
    }

    @Test
    void atualizarReceitaExistenteDoUsuarioDeveSalvarAEntidadeBuscada() {
        Long id = 12L;
        Usuario dono = new Usuario();
        dono.setId(3L);
        Receita existente = new Receita();
        existente.setId(id);
        existente.setUsuario(dono);

        Usuario usuarioInformado = new Usuario();
        usuarioInformado.setId(3L);
        Receita dadosAtualizados = new Receita();
        dadosAtualizados.setDescricao("Salário atualizado");
        dadosAtualizados.setValor(new BigDecimal("2500.00"));
        dadosAtualizados.setData(LocalDate.of(2026, 11, 27));
        dadosAtualizados.setUsuario(usuarioInformado);

        when(usuarioRepository.findById(3L)).thenReturn(Optional.of(dono));
        when(receitaRepository.findByIdAndUsuarioId(id, 3L)).thenReturn(Optional.of(existente));
        when(receitaRepository.save(existente)).thenReturn(existente);

        Receita resultado = receitaService.atualizarReceita(3L, id, dadosAtualizados);

        assertEquals(id, resultado.getId());
        assertEquals("Salário atualizado", resultado.getDescricao());
        assertEquals(new BigDecimal("2500.00"), resultado.getValor());
        assertEquals(LocalDate.of(2026, 11, 27), resultado.getData());
        assertEquals(dono, resultado.getUsuario());
        verify(receitaRepository).save(existente);
        verify(receitaRepository, never()).save(dadosAtualizados);
    }

    @Test
    void atualizarReceitaDeOutroUsuarioDeveRetornarNaoEncontradoSemSalvar() {
        Long id = 12L;
        Usuario dono = new Usuario();
        dono.setId(3L);
        Receita existente = new Receita();
        existente.setId(id);
        existente.setUsuario(dono);
        Usuario outroUsuario = new Usuario();
        outroUsuario.setId(4L);
        Receita dadosAtualizados = new Receita();
        dadosAtualizados.setUsuario(outroUsuario);
        when(usuarioRepository.findById(4L)).thenReturn(Optional.of(outroUsuario));
        when(receitaRepository.findByIdAndUsuarioId(id, 4L)).thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> receitaService.atualizarReceita(4L, id, dadosAtualizados));

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
        assertEquals("Receita não encontrada", exception.getReason());
        verify(receitaRepository, never()).save(any());
    }

    @Test
    void listarReceitaInexistenteDeveRetornarNaoEncontrado() {
        Long id = 12L;
        when(receitaRepository.findById(id)).thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> receitaService.listarReceitaPorId(id));

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
        assertEquals("Receita não encontrada", exception.getReason());
    }
}
