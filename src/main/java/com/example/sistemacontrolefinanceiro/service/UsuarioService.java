package com.example.sistemacontrolefinanceiro.service;

import com.example.sistemacontrolefinanceiro.config.TokenProvider;
import com.example.sistemacontrolefinanceiro.dto.requestDTO.LoginRequestDTO;
import com.example.sistemacontrolefinanceiro.dto.responseDTO.TokenResponseDTO;
import com.example.sistemacontrolefinanceiro.entity.RolesEntity;
import com.example.sistemacontrolefinanceiro.enums.RolesTypEnum;
import com.example.sistemacontrolefinanceiro.exception.SenhaIncorretaException;
import com.example.sistemacontrolefinanceiro.exception.UsuarioJaExisteException;
import com.example.sistemacontrolefinanceiro.exception.UsuarioNaoEncontradoException;
import com.example.sistemacontrolefinanceiro.model.Usuario;
import com.example.sistemacontrolefinanceiro.repository.RolesRepository;
import com.example.sistemacontrolefinanceiro.repository.UsuarioRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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


    public Usuario atualizarUsuario(Usuario usuario) {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        String email = authentication.getName();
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

            return new TokenResponseDTO(token,expirationTime);
        } catch (BadCredentialsException e ){
                throw new SenhaIncorretaException("Senha incorreta!");
            }
        }

    public void deletarUsuario(Long id) {
        boolean usuarioExiste = usuarioRepository.existsById(id);
        if (!usuarioExiste) {
            throw new UsuarioNaoEncontradoException("Usuário não encontrado!");
        }
        usuarioRepository.deleteById(id);
    }

    public Usuario listarUsuarioPorId(Long id) {
        boolean usuarioExiste = usuarioRepository.existsById(id);
        if (!usuarioExiste) {
            throw new UsuarioNaoEncontradoException("Usuário não encontrado!");
        }
        return usuarioRepository.findById(id).get();
    }

