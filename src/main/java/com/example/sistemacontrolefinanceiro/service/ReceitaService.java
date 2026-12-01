package com.example.sistemacontrolefinanceiro.service;

import com.example.sistemacontrolefinanceiro.model.Receita;
import com.example.sistemacontrolefinanceiro.model.Usuario;
import com.example.sistemacontrolefinanceiro.repository.ReceitaRepository;
import com.example.sistemacontrolefinanceiro.repository.UsuarioRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ReceitaService {

    private final UsuarioService usuarioService;
    private final ReceitaRepository receitaRepository;
    private final UsuarioRepository usuarioRepository;

    public ReceitaService(ReceitaRepository receitaRepository, UsuarioService usuarioService, UsuarioRepository usuarioRepository) {
        this.usuarioService = usuarioService;
        this.receitaRepository = receitaRepository;
        this.usuarioRepository = usuarioRepository;
    }

    public Receita salvarReceita(Receita receita) {

        Usuario usuario = usuarioService.listarUsuarioPorId(receita.getUsuario().getId());
        receita.setUsuario(usuario);

        return receitaRepository.save(receita);
    }

    public Receita listarReceitaPorId(Long id) {
        return receitaRepository.findById(id).orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Receita não encontrada"));
    }

    public Receita atualizarReceita(Long usuarioId, Long receitaId, Receita dadosNovos) {
        if (usuarioId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "nome do usuário é obrigatório");
        }
        if (receitaId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "ID da receita é obrigatório");
        }
        if (dadosNovos == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Dados da receita são obrigatórios");
        }

        if (!usuarioRepository.existsById(usuarioId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario nao encontrado");
        }

        Receita receitaExistente = receitaRepository.findByIdAndUsuarioId(receitaId, usuarioId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Receita não encontrada"));

        receitaExistente.setDescricao(dadosNovos.getDescricao());
        receitaExistente.setValor(dadosNovos.getValor());
        receitaExistente.setData(dadosNovos.getData());

        return receitaRepository.save(receitaExistente);
    }
}
