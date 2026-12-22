package com.example.sistemacontrolefinanceiro.controller;

import com.example.sistemacontrolefinanceiro.mapper.DespesaMapper;
import com.example.sistemacontrolefinanceiro.model.Despesa;
import com.example.sistemacontrolefinanceiro.model.Usuario;
import com.example.sistemacontrolefinanceiro.service.DespesaService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class DespesaControllerTest {

    @Test
    void consultasNaoExposUsuarioNemSenhaNasRespostas() throws Exception {
        Usuario usuario = new Usuario();
        usuario.setId(7L);
        usuario.setNome("Maria");
        usuario.setEmail("maria@example.com");
        usuario.setSenha("$2a$10$hash");

        Despesa despesa = new Despesa();
        despesa.setId(12L);
        despesa.setDescricao("Conta de luz");
        despesa.setUsuario(usuario);

        DespesaService service = mock(DespesaService.class);
        when(service.listarDespesas(7L)).thenReturn(List.of(despesa));
        when(service.buscarPorId(12L)).thenReturn(despesa);

        DespesaController controller = new DespesaController(service, new DespesaMapper());
        ObjectMapper objectMapper = new ObjectMapper();

        String listaJson = objectMapper.writeValueAsString(controller.listar(7L));
        String despesaJson = objectMapper.writeValueAsString(controller.buscarDespesaPorId(12L));

        assertTrue(listaJson.contains("\"descricao\":\"Conta de luz\""));
        assertFalse(listaJson.contains("\"usuario\""));
        assertFalse(listaJson.contains("\"senha\""));
        assertTrue(despesaJson.contains("\"descricao\":\"Conta de luz\""));
        assertFalse(despesaJson.contains("\"usuario\""));
        assertFalse(despesaJson.contains("\"senha\""));
    }
}
