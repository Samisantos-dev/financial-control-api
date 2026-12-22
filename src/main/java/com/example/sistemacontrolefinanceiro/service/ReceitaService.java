package com.example.sistemacontrolefinanceiro.service;

import com.example.sistemacontrolefinanceiro.exception.UsuarioNaoEncontradoException;
import com.example.sistemacontrolefinanceiro.model.Receita;
import com.example.sistemacontrolefinanceiro.model.Usuario;
import com.example.sistemacontrolefinanceiro.repository.ReceitaRepository;
import com.example.sistemacontrolefinanceiro.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@RequiredArgsConstructor
@Service
public class ReceitaService {

    private final ReceitaRepository receitaRepository;
    private final UsuarioRepository usuarioRepository;

    @Transactional
    public Receita salvarReceita(Receita receita) {
        if (receita == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Dados da receita são obrigatórios");
        }

        Usuario usuario = obterUsuarioAutenticado();
        receita.setUsuario(usuario);
        return receitaRepository.save(receita);
    }

    @Transactional
    public Receita atualizarReceita(Long receitaId, Receita dadosNovos) {
        if (receitaId == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "ID da receita é obrigatório");
        }

        if (dadosNovos == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Dados da receita são obrigatórios");
        }

        Usuario usuario = obterUsuarioAutenticado();

        Receita receitaExistente = receitaRepository
                .findByIdAndUsuarioId(receitaId, usuario.getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Receita não encontrada"));

        receitaExistente.setDescricao(dadosNovos.getDescricao());
        receitaExistente.setValor(dadosNovos.getValor());
        receitaExistente.setData(dadosNovos.getData());

        return receitaRepository.save(receitaExistente);
    }

    private Usuario obterUsuarioAutenticado() {
        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()
                || "anonymousUser".equals(authentication.getName())) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED, "Usuário não autenticado");
        }

        String email = authentication.getName();
        return usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new UsuarioNaoEncontradoException(email));
    }
}