package com.example.sistemacontrolefinanceiro.controller;

import com.example.sistemacontrolefinanceiro.dto.requestDTO.OrcamentoRequestDTO;
import com.example.sistemacontrolefinanceiro.dto.responseDTO.OrcamentoResponseDTO;
import com.example.sistemacontrolefinanceiro.model.Orcamento;
import com.example.sistemacontrolefinanceiro.service.OrcamentoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.time.YearMonth;
import java.util.List;

@RequiredArgsConstructor
@RestController
@RequestMapping("/orcamentos")
public class OrcamentoController {

    private final OrcamentoService orcamentoService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OrcamentoResponseDTO criar(@Valid @RequestBody OrcamentoRequestDTO request) {
        return orcamentoService.criarOrcamento(request);
    }

    @GetMapping
    public List<OrcamentoResponseDTO> listar(
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM") YearMonth mes) {
        return orcamentoService.listarOrcamentos(mes);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void remover(@PathVariable Long id) {
        Orcamento orcamento = new Orcamento();
        orcamento.setId(id);
        orcamentoService.removerOrcamento(orcamento);
    }
}
