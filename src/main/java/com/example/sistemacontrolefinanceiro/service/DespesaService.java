package com.example.sistemacontrolefinanceiro.service;

import com.example.sistemacontrolefinanceiro.exception.DespesaNaoEncontradaException;
import com.example.sistemacontrolefinanceiro.exception.UsuarioNaoEncontradoException;
import com.example.sistemacontrolefinanceiro.enums.StatusPagamentoEnum;
import com.example.sistemacontrolefinanceiro.model.Despesa;
import com.example.sistemacontrolefinanceiro.model.Usuario;
import com.example.sistemacontrolefinanceiro.repository.DespesaRepository;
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
public class DespesaService {

    private final DespesaRepository despesaRepository;
    private final UsuarioRepository usuarioRepository;

    @Transactional
    public Despesa salvarDespesa(Despesa despesa) {
        if (despesa == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Dados da despesa são obrigatórios");
        }

        despesa.setUsuario(obterUsuarioAutenticado());
        atualizarStatusPagamento(despesa);
        return despesaRepository.save(despesa);
    }

    @Transactional
    public Despesa atualizarDespesa(Despesa despesa) {
        if (despesa == null || despesa.getId() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "ID e dados da despesa são obrigatórios");
        }

        Usuario usuario = obterUsuarioAutenticado();

        Despesa existente = despesaRepository
                .findByIdAndUsuarioId(despesa.getId(), usuario.getId())
                .orElseThrow(() -> new DespesaNaoEncontradaException("Despesa não encontrada!"));
        if (despesa.getStatusPagamentoEnum() == null
                && existente.getStatusPagamentoEnum() == StatusPagamentoEnum.PAGO) {
            existente.setStatusPagamentoEnum(StatusPagamentoEnum.PAGO);
        }

        existente.setValor(despesa.getValor());
        existente.setDescricao(despesa.getDescricao());
        existente.setData(despesa.getData());
        existente.setDataVencimento(despesa.getDataVencimento());
        existente.setCategoriaEnum(despesa.getCategoriaEnum());
        existente.setFormaPagamentoEnum(despesa.getFormaPagamentoEnum());
        if (despesa.getStatusPagamentoEnum() != null) {
            existente.setStatusPagamentoEnum(despesa.getStatusPagamentoEnum());
        }

        atualizarStatusPagamento(existente);
        return despesaRepository.save(existente);
    }

    @Transactional
    public void remover(Despesa despesa) {
        if (despesa == null || despesa.getId() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "ID da despesa é obrigatório");
        }

        Usuario usuario = obterUsuarioAutenticado();
        Despesa existente = despesaRepository
                .findByIdAndUsuarioId(despesa.getId(), usuario.getId())
                .orElseThrow(() -> new DespesaNaoEncontradaException("Despesa não encontrada!"));
        despesaRepository.delete(existente);
    }

    @Transactional
    public List<Despesa> listarDespesas(Long usuarioId) {
        Usuario usuario = obterUsuarioSolicitado(usuarioId);
        List<Despesa> despesas = despesaRepository.findByUsuarioId(usuario.getId());
        despesas.forEach(this::atualizarStatusPagamento);
        return despesas;
    }

    @Transactional(readOnly = true)
    public BigDecimal calcularTotalDespesas(Long usuarioId) {
        Usuario usuario = obterUsuarioSolicitado(usuarioId);
        return despesaRepository.somarValoresPorUsuarioId(usuario.getId());
    }

    @Transactional(readOnly = true)
    public BigDecimal calcularTotalDespesasNoMes(Long usuarioId, YearMonth mes) {
        if (mes == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Mês é obrigatório");
        }

        Usuario usuario = obterUsuarioSolicitado(usuarioId);
        LocalDate inicio = mes.atDay(1);
        LocalDate fim = mes.plusMonths(1).atDay(1);
        return despesaRepository.somarValoresPorUsuarioIdNoPeriodo(usuario.getId(), inicio, fim);
    }

    @Transactional
    public Despesa buscarPorId(Long id) {
        if (id == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "ID da despesa é obrigatório");
        }

        Usuario usuario = obterUsuarioAutenticado();
        Despesa despesa = despesaRepository.findByIdAndUsuarioId(id, usuario.getId())
                .orElseThrow(() -> new DespesaNaoEncontradaException("Despesa não encontrada!"));
        atualizarStatusPagamento(despesa);
        return despesa;
    }

    private Usuario obterUsuarioSolicitado(Long usuarioId) {
        if (usuarioId == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "ID do usuário é obrigatório");
        }

        Usuario usuario = obterUsuarioAutenticado();
        if (!Objects.equals(usuario.getId(), usuarioId)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "Você não pode acessar as despesas de outro usuário");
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

    private void atualizarStatusPagamento(Despesa despesa) {

        boolean jaPaga = despesa.getStatusPagamentoEnum() == StatusPagamentoEnum.PAGO;
        boolean semVencimento = despesa.getDataVencimento() == null;
        if (jaPaga || semVencimento) {
            return;
        }

        if (despesa.getDataVencimento().isBefore(LocalDate.now())) {
            despesa.setStatusPagamentoEnum(StatusPagamentoEnum.ATRASADO);
        } else {
            despesa.setStatusPagamentoEnum(StatusPagamentoEnum.PENDENTE);
        }
    }
    }