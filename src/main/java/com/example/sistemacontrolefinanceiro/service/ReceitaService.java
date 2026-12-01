package com.example.sistemacontrolefinanceiro.service;

import com.example.sistemacontrolefinanceiro.model.Receita;
import com.example.sistemacontrolefinanceiro.model.Usuario;
import com.example.sistemacontrolefinanceiro.repository.ReceitaRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.Objects;

@Service
public class ReceitaService {

    private final UsuarioService usuarioService;
    private final ReceitaRepository receitaRepository;

    public ReceitaService(ReceitaRepository receitaRepository, UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
        this.receitaRepository = receitaRepository;
    }

    public Receita salvarReceita(Receita receita) {

        Usuario usuario = usuarioService.listarUsuarioPorId(receita.getUsuario().getId());
        receita.setUsuario(usuario);

        return receitaRepository.save(receita);
    }

    public Receita listarReceitaPorId(Long id) {
        return receitaRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Receita não encontrada"));
    }

    public Receita atualizarReceita(Long id, Receita dadosAtualizados) {
        Receita receitaExistente = listarReceitaPorId(id);
        Long usuarioId = dadosAtualizados.getUsuario() == null
                ? null
                : dadosAtualizados.getUsuario().getId();

        if (receitaExistente.getUsuario() == null
                || !Objects.equals(receitaExistente.getUsuario().getId(), usuarioId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Receita não encontrada");
        }

        receitaExistente.setDescricao(dadosAtualizados.getDescricao());
        receitaExistente.setValor(dadosAtualizados.getValor());
        receitaExistente.setData(dadosAtualizados.getData());


        return receitaRepository.save(receitaExistente);
    }
}