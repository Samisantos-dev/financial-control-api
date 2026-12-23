package com.example.sistemacontrolefinanceiro.controller;


import com.example.sistemacontrolefinanceiro.dto.requestDTO.ReceitaRequestDTO;
import com.example.sistemacontrolefinanceiro.dto.responseDTO.ReceitaResponseDTO;
import com.example.sistemacontrolefinanceiro.mapper.ReceitaMapper;
import com.example.sistemacontrolefinanceiro.model.Receita;
import com.example.sistemacontrolefinanceiro.service.ReceitaService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;

// Controller: recebe as requisições HTTP e devolve as respostas.
// Não tem regra de negócio, só repassa o trabalho para o Categoria.

@RestController
@RequestMapping("/receita")
@AllArgsConstructor
public class ReceitaController {

    private final ReceitaService receitaService;
    private final ReceitaMapper receitaMapper;


    @PostMapping("/salvar")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public ReceitaResponseDTO salvarReceita(
            @Valid @RequestBody ReceitaRequestDTO dto) {
        Receita receita = receitaMapper.toEntity(dto);
        Receita salvar = receitaService.salvarReceita(receita);

        return receitaMapper.toResponse(salvar);
    }

    @PutMapping("/atualizar/{id}")
    @ResponseStatus(HttpStatus.OK)
    public ReceitaResponseDTO atualizarReceita(
            @PathVariable Long id,
            @Valid @RequestBody ReceitaRequestDTO dto) {

        Receita dadosNovos = receitaMapper.toEntity(dto);

        Receita receitaAtualizada =
                receitaService.atualizarReceita(id, dadosNovos);

        return receitaMapper.toResponse(receitaAtualizada);
    }

    @GetMapping("/usuarios/{usuarioid}")
    public List<ReceitaResponseDTO> listarReceitas(
            @PathVariable("usuarioid") Long usuarioId) {
        return receitaService.listarReceitas(usuarioId).stream()
                .map(receitaMapper::toResponse)
                .toList();
    }

    @GetMapping("/usuarios/{usuarioid}/total")
    public BigDecimal calcularTotalReceitas(
            @PathVariable("usuarioid") Long usuarioId) {
        return receitaService.calcularTotalReceitas(usuarioId);
    }

    @GetMapping("/usuarios/{usuarioid}/total-mes")
    public BigDecimal calcularTotalReceitasNoMes(
            @PathVariable("usuarioid") Long usuarioId,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM") YearMonth mes) {
        return receitaService.calcularTotalReceitasNoMes(usuarioId, mes);
    }

    @GetMapping("/{id}")
    public ReceitaResponseDTO buscarReceitaPorId(@PathVariable Long id) {
        return receitaMapper.toResponse(receitaService.buscarPorId(id));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removerReceita(@PathVariable Long id) {
        receitaService.removerReceita(id);
    }
}
