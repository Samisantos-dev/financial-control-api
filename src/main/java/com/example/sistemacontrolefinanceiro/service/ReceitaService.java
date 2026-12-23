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

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Objects;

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

    @Transactional(readOnly = true)
    public List<Receita> listarReceitas(Long usuarioId) {
        Usuario usuario = obterUsuarioSolicitado(usuarioId);
        return receitaRepository.findByUsuarioId(usuario.getId());
    }

    @Transactional(readOnly = true)
    public BigDecimal calcularTotalReceitas(Long usuarioId) {
        Usuario usuario = obterUsuarioSolicitado(usuarioId);
        return receitaRepository.somarValoresPorUsuarioId(usuario.getId());
    }

    @Transactional(readOnly = true)
    public BigDecimal calcularTotalReceitasNoMes(Long usuarioId, YearMonth mes) {
        if (mes == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Mês é obrigatório");
        }

        Usuario usuario = obterUsuarioSolicitado(usuarioId);
        LocalDate inicio = mes.atDay(1);
        LocalDate fim = mes.plusMonths(1).atDay(1);
        return receitaRepository.somarValoresPorUsuarioIdNoPeriodo(usuario.getId(), inicio, fim);
    }

    @Transactional(readOnly = true)
    public Receita buscarPorId(Long receitaId) {
        if (receitaId == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "ID da receita é obrigatório");
        }

        Usuario usuario = obterUsuarioAutenticado();
        return receitaRepository.findByIdAndUsuarioId(receitaId, usuario.getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Receita não encontrada"));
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

    @Transactional
    public void removerReceita(Long receitaId) {
        if (receitaId == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "ID da receita é obrigatório");
        }

        Usuario usuario = obterUsuarioAutenticado();
        Receita receita = receitaRepository.findByIdAndUsuarioId(receitaId, usuario.getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Receita não encontrada"));
        receitaRepository.delete(receita);
    }

    private Usuario obterUsuarioSolicitado(Long usuarioId) {
        if (usuarioId == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "ID do usuário é obrigatório");
        }

        Usuario usuario = obterUsuarioAutenticado();
        if (!Objects.equals(usuario.getId(), usuarioId)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "Você não pode acessar as receitas de outro usuário");
        }
        return usuario;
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