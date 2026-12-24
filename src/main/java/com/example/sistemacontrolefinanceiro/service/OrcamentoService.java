package com.example.sistemacontrolefinanceiro.service;

import com.example.sistemacontrolefinanceiro.dto.requestDTO.OrcamentoRequestDTO;
import com.example.sistemacontrolefinanceiro.dto.responseDTO.OrcamentoResponseDTO;
import com.example.sistemacontrolefinanceiro.exception.UsuarioNaoEncontradoException;
import com.example.sistemacontrolefinanceiro.model.Orcamento;
import com.example.sistemacontrolefinanceiro.model.Usuario;
import com.example.sistemacontrolefinanceiro.repository.DespesaRepository;
import com.example.sistemacontrolefinanceiro.repository.OrcamentoRepository;
import com.example.sistemacontrolefinanceiro.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

@RequiredArgsConstructor
@Service
public class OrcamentoService {

    private final OrcamentoRepository orcamentoRepository;
    private final DespesaRepository despesaRepository;
    private final UsuarioRepository usuarioRepository;

    @Transactional
    public OrcamentoResponseDTO criarOrcamento(OrcamentoRequestDTO request) {
        if (request == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Dados do orçamento são obrigatórios");
        }

        Usuario usuario = obterUsuarioAutenticado();
        YearMonth mes = YearMonth.parse(request.getMes());
        if (orcamentoRepository.existsByUsuarioIdAndCategoriaEnumAndMes(
                usuario.getId(), request.getCategoriaEnum(), request.getMes())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Já existe um orçamento para essa categoria neste mês");
        }

        Orcamento orcamento = new Orcamento();
        orcamento.setCategoriaEnum(request.getCategoriaEnum());
        orcamento.setValorLimite(request.getValorLimite());
        orcamento.setMes(request.getMes());
        orcamento.setUsuario(usuario);

        try {
            orcamento = orcamentoRepository.saveAndFlush(orcamento);
        } catch (DataIntegrityViolationException exception) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Já existe um orçamento para essa categoria neste mês", exception);
        }

        return toResponse(orcamento, mes);
    }

    @Transactional(readOnly = true)
    public List<OrcamentoResponseDTO> listarOrcamentos(YearMonth mes) {
        if (mes == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Mês é obrigatório");
        }

        Usuario usuario = obterUsuarioAutenticado();
        return orcamentoRepository.findByUsuarioIdAndMesOrderByCategoriaEnumAsc(
                        usuario.getId(), mes.toString())
                .stream()
                .map(orcamento -> toResponse(orcamento, mes))
                .toList();
    }

    @Transactional
    public void removerOrcamento(Orcamento orcamento) {
        if (orcamento == null || orcamento.getId() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "ID do orçamento é obrigatório");
        }

        Usuario usuario = obterUsuarioAutenticado();
        Orcamento existente = orcamentoRepository
                .findByIdAndUsuarioId(orcamento.getId(), usuario.getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Orçamento não encontrado"));
        orcamentoRepository.delete(existente);
    }

    private OrcamentoResponseDTO toResponse(Orcamento orcamento, YearMonth mes) {
        BigDecimal gasto = despesaRepository.somarValoresPorUsuarioCategoriaNoPeriodo(
                orcamento.getUsuario().getId(),
                orcamento.getCategoriaEnum(),
                mes.atDay(1),
                mes.plusMonths(1).atDay(1));
        BigDecimal disponivel = orcamento.getValorLimite().subtract(gasto);
        BigDecimal percentual = gasto
                .multiply(BigDecimal.valueOf(100))
                .divide(orcamento.getValorLimite(), 2, RoundingMode.HALF_UP);

        OrcamentoResponseDTO response = new OrcamentoResponseDTO();
        response.setId(orcamento.getId());
        response.setCategoriaEnum(orcamento.getCategoriaEnum());
        response.setValorLimite(orcamento.getValorLimite());
        response.setMes(orcamento.getMes());
        response.setValorGasto(gasto);
        response.setValorDisponivel(disponivel);
        response.setPercentualUtilizado(percentual);
        return response;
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
