package com.example.sistemacontrolefinanceiro.service;

import com.example.sistemacontrolefinanceiro.exception.SenhaIncorretaException;
import com.example.sistemacontrolefinanceiro.exception.UsuarioJaExisteException;
import com.example.sistemacontrolefinanceiro.exception.UsuarioNaoEncontradoException;
import com.example.sistemacontrolefinanceiro.model.Usuario;
import com.example.sistemacontrolefinanceiro.repository.RolesRepository;
import com.example.sistemacontrolefinanceiro.repository.UsuarioRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.Optional;

@RequiredArgsConstructor
@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final RolesRepository rolesRepository;

    public Usuario cadastrarUsuario(Usuario usuario) {
        boolean emailJaExistente = usuarioRepository.existsByEmail(usuario.getEmail());
        if (emailJaExistente) {
            throw new UsuarioJaExisteException("E-mail já cadastrado!");
        }
        return usuarioRepository.save(usuario);
    }

    public Usuario atualizarUsuario(Long id, Usuario usuario) {
        boolean usuarioExiste = usuarioRepository.existsById(id);
        if (!usuarioExiste) {
            throw new UsuarioNaoEncontradoException("ID não encontrado!");
        }
        //Essa linha coloca o ID recebido da URL dentro do objeto Usuario.
        usuario.setId(id);

        return usuarioRepository.save(usuario);
    }

    // Criar um boolean para validar a entrada de login
    public Usuario loginUsuario(Usuario usuario) {

        Optional<Usuario> usuarioEncontrado = usuarioRepository.findByEmail(usuario.getEmail());
        if (usuarioEncontrado.isEmpty()) {
            throw new UsuarioNaoEncontradoException("Usuário não encontrado!");

        } else if (usuarioEncontrado.get().getSenha().equals(usuario.getSenha())) {
            return usuarioEncontrado.orElse(null);

        } else {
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

}