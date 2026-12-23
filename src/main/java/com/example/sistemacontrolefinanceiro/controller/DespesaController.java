package com.example.sistemacontrolefinanceiro.controller;

import com.example.sistemacontrolefinanceiro.dto.requestDTO.DespesaRequestDTO;
import com.example.sistemacontrolefinanceiro.dto.responseDTO.DespesaResponseDTO;
import com.example.sistemacontrolefinanceiro.mapper.DespesaMapper;
import com.example.sistemacontrolefinanceiro.model.Despesa;
import com.example.sistemacontrolefinanceiro.service.DespesaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;

@RequiredArgsConstructor
@RestController
@RequestMapping("/despesas")

public class DespesaController {

    private final DespesaService despesaService;
    private final DespesaMapper despesaMapper;


    @PostMapping("/salvar")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public DespesaResponseDTO salvar(
            @Valid @RequestBody DespesaRequestDTO dto) {
        Despesa despesa = despesaMapper.toEntity(dto);
        Despesa salvo = despesaService.salvarDespesa(despesa);
        return despesaMapper.toResponse(salvo);

    }

    @PutMapping("/atualizar/{id}")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public DespesaResponseDTO atualizar(
            @PathVariable Long id, @Valid
            @RequestBody DespesaRequestDTO dto) {
        Despesa despesa = despesaMapper.toEntity(dto);
        despesa.setId(id);

        Despesa atualizada = despesaService.atualizarDespesa(despesa);

        return despesaMapper.toResponse(atualizada);
    }

    @GetMapping("/usuarios/{usuarioid}/")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public List<DespesaResponseDTO> listar(
            @PathVariable("usuarioid") Long usuarioId) {
        return despesaService.listarDespesas(usuarioId).stream()
                .map(despesaMapper::toResponse)
                .toList();
    }

    @GetMapping("/usuarios/{usuarioid}/total")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public BigDecimal calcularTotalDespesas(
            @PathVariable("usuarioid") Long usuarioId) {
        return despesaService.calcularTotalDespesas(usuarioId);
    }

    @GetMapping("/usuarios/{usuarioid}/total-mes")
    public BigDecimal calcularTotalDespesasNoMes(
            @PathVariable("usuarioid") Long usuarioId,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM") YearMonth mes) {
        return despesaService.calcularTotalDespesasNoMes(usuarioId, mes);
    }

    @GetMapping("/despesas/{id}")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public DespesaResponseDTO buscarDespesaPorId(
            @PathVariable Long id) {
        return despesaMapper.toResponse(despesaService.buscarPorId(id));
    }

    @DeleteMapping("/remover")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public void remover(
            @RequestBody Despesa despesa) {
        despesaService.remover(despesa);
    }
}
