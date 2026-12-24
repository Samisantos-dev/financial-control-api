package com.example.sistemacontrolefinanceiro.service;

import com.example.sistemacontrolefinanceiro.config.TokenProvider;
import com.example.sistemacontrolefinanceiro.dto.requestDTO.LoginRequestDTO;
import com.example.sistemacontrolefinanceiro.dto.requestDTO.UsuarioRequestDTO;
import com.example.sistemacontrolefinanceiro.dto.responseDTO.TokenResponseDTO;
import com.example.sistemacontrolefinanceiro.dto.responseDTO.UsuarioResponseDTO;
import com.example.sistemacontrolefinanceiro.entity.RolesEntity;
import com.example.sistemacontrolefinanceiro.enums.RolesTypEnum;
import com.example.sistemacontrolefinanceiro.exception.EmailJaCadastradoException;
import com.example.sistemacontrolefinanceiro.exception.SenhaIncorretaException;
import com.example.sistemacontrolefinanceiro.exception.UsuarioJaExisteException;
import com.example.sistemacontrolefinanceiro.exception.UsuarioNaoEncontradoException;
import com.example.sistemacontrolefinanceiro.model.Usuario;
import com.example.sistemacontrolefinanceiro.repository.RolesRepository;
import com.example.sistemacontrolefinanceiro.repository.UsuarioRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.Objects;
import java.util.Set;

@RequiredArgsConstructor
@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final RolesRepository rolesRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final TokenProvider tokenProvider;
    @Value("${jwt.JWT_EXPIRATION}")
    private long expirationTime;

    @Transactional
    public Usuario cadastrarUsuario(Usuario usuario) {
        boolean emailJaExistente = usuarioRepository.existsByEmail(usuario.getEmail());
        if (emailJaExistente) {
            throw new UsuarioJaExisteException("E-mail já cadastrado!");
        }
        RolesEntity roles = rolesRepository.findByNome(RolesTypEnum.ROLES_USUARIO.name())
                .orElseGet(() -> rolesRepository.save(RolesEntity.builder()
                        .nome(RolesTypEnum.ROLES_USUARIO.name())
                        .build()));

        usuario.setSenha(passwordEncoder.encode(usuario.getSenha()));
        usuario.setRoles(Set.of(roles));

        return usuarioRepository.save(usuario);
    }

    @Transactional(readOnly = true)
    public Usuario buscarUsuarioAutenticado() {
        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()
                || "anonymousUser".equals(authentication.getName())) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED, "Usuário não autenticado");
        }

        return usuarioRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new UsuarioNaoEncontradoException(
                        "Usuário não encontrado"));
    }

    @Transactional
    public UsuarioResponseDTO atualizarUsuario(UsuarioRequestDTO dadosNovos) {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()
                || "anonymousUser".equals(authentication.getName())) {
            throw new UsuarioNaoEncontradoException("Usuario nao autenticado");
        }

        String email = authentication.getName();

        Usuario usuarioExistente = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new UsuarioNaoEncontradoException("Email não registrado!"));

        // se mudou o email, ele não pode ser de outra pessoa d
        if (!dadosNovos.getEmail().equals(usuarioExistente.getEmail())
                && usuarioRepository.findByEmail(dadosNovos.getEmail())
                .filter(usuario -> !Objects.equals(usuario.getId(), usuarioExistente.getId()))
                .isPresent()) {
            throw new EmailJaCadastradoException("Email já em uso!");
        }

        usuarioExistente.setNome(dadosNovos.getNome());
        usuarioExistente.setEmail(dadosNovos.getEmail());
        usuarioExistente.setSenha(passwordEncoder.encode(dadosNovos.getSenha()));

        Usuario salvo = usuarioRepository.save(usuarioExistente);

        UsuarioResponseDTO resposta = new UsuarioResponseDTO();
        resposta.setId(salvo.getId());
        resposta.setNome(salvo.getNome());
        resposta.setEmail(salvo.getEmail());
        return resposta;
    }

    public TokenResponseDTO loginUsuario(LoginRequestDTO usuario) {

        if (!usuarioRepository.findByEmail
                (usuario.getEmail()).isPresent()) {
            throw new UsuarioNaoEncontradoException("email nao registrado!");
        }
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(usuario.getEmail(), usuario.getSenha())
            );
            String token = tokenProvider.gerarToken(authentication);

            return new TokenResponseDTO(token, expirationTime);
        } catch (BadCredentialsException e) {
            throw new SenhaIncorretaException("Senha incorreta!");
        }
    }

    @Transactional
    public void deletarUsuario(Long id) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()
                || "anonymousUser".equals(authentication.getName())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Usuário não autenticado");
        }

        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new UsuarioNaoEncontradoException("Usuário não encontrado!"));
        if (!authentication.getName().equals(usuario.getEmail())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Você não pode excluir outro usuário");
        }

        usuarioRepository.delete(usuario);
    }
}


