package com.example.sistemacontrolefinanceiro.service;

import com.example.sistemacontrolefinanceiro.config.TokenProvider;
import com.example.sistemacontrolefinanceiro.dto.responseDTO.UsuarioResponseDTO;
import com.example.sistemacontrolefinanceiro.mapper.UsuarioMapper;
import com.example.sistemacontrolefinanceiro.model.Usuario;
import com.example.sistemacontrolefinanceiro.repository.RolesRepository;
import com.example.sistemacontrolefinanceiro.repository.UsuarioRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class UsuarioServiceTest {

    private final UsuarioRepository usuarioRepository = mock(UsuarioRepository.class);
    private final UsuarioService usuarioService = new UsuarioService(
            usuarioRepository,
            mock(RolesRepository.class),
            mock(PasswordEncoder.class),
            mock(org.springframework.security.authentication.AuthenticationManager.class),
            mock(TokenProvider.class));

    @AfterEach
    void limparContextoDeSeguranca() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void buscaUsuarioPeloEmailAutenticadoERetornaIdSemSenha() throws Exception {
        Usuario usuario = new Usuario();
        usuario.setId(42L);
        usuario.setNome("Maria");
        usuario.setEmail("maria@example.com");
        usuario.setSenha("$2a$10$hash");
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("maria@example.com", null, List.of()));
        when(usuarioRepository.findByEmail("maria@example.com"))
                .thenReturn(Optional.of(usuario));

        UsuarioResponseDTO resposta =
                new UsuarioMapper().toResponse(usuarioService.buscarUsuarioAutenticado());
        String json = new ObjectMapper().writeValueAsString(resposta);

        assertEquals(42L, resposta.getId());
        assertTrue(json.contains("\"id\":42"));
        assertFalse(json.contains("senha"));
    }

    @Test
    void rejeitaConsultaSemUsuarioAutenticado() {
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                usuarioService::buscarUsuarioAutenticado);

        assertEquals(HttpStatus.UNAUTHORIZED, exception.getStatusCode());
        verifyNoInteractions(usuarioRepository);
    }
}
