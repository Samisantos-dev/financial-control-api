package com.example.sistemacontrolefinanceiro.controller;


import com.example.sistemacontrolefinanceiro.dto.ReceitaRequestDTO;
import com.example.sistemacontrolefinanceiro.dto.ReceitaResponseDTO;
import com.example.sistemacontrolefinanceiro.mapper.ReceitaMapper;
import com.example.sistemacontrolefinanceiro.model.Receita;
import com.example.sistemacontrolefinanceiro.repository.ReceitaRepository;
import com.example.sistemacontrolefinanceiro.repository.UsuarioRepository;
import com.example.sistemacontrolefinanceiro.service.ReceitaService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

// Controller: recebe as requisições HTTP e devolve as respostas.
// Não tem regra de negócio, só repassa o trabalho para o Categoria.

@RestController
@RequestMapping({"/receita", "/receitas"})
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
    @ResponseStatus(HttpStatus.ACCEPTED)
    public ReceitaResponseDTO atualizarReceita(@PathVariable Long id,
                                               @Valid @RequestBody ReceitaRequestDTO dto) {
        Receita dadosAtualizados = receitaMapper.toEntity(dto);
        Receita receitaAtualizada = receitaService.atualizarReceita(dto.getUsuarioId(), id, dadosAtualizados);

        return receitaMapper.toResponse(receitaAtualizada);
    }

}
