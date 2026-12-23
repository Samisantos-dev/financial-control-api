package com.example.sistemacontrolefinanceiro.controller;

import com.example.sistemacontrolefinanceiro.dto.responseDTO.FinanceiroResponseDTO;
import com.example.sistemacontrolefinanceiro.service.ResumoFinanceiroService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.YearMonth;

@RequiredArgsConstructor
@RestController
@RequestMapping("/dashboard")
public class FinanceiroController {

    private final ResumoFinanceiroService resumoFinanceiroService;

    @GetMapping("/usuarios/{usuarioId}/resumo")
    public FinanceiroResponseDTO obterResumo(
            @PathVariable Long usuarioId,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM") YearMonth mes) {
        return resumoFinanceiroService.obterResumo(usuarioId, mes);
    }
}
