package com.example.sistemacontrolefinanceiro.controller;

import com.example.sistemacontrolefinanceiro.dto.requestDTO.LoginRequestDTO;
import com.example.sistemacontrolefinanceiro.dto.responseDTO.TokenResponseDTO;
import com.example.sistemacontrolefinanceiro.dto.requestDTO.UsuarioRequestDTO;
import com.example.sistemacontrolefinanceiro.dto.responseDTO.UsuarioResponseDTO;
import com.example.sistemacontrolefinanceiro.mapper.UsuarioMapper;
import com.example.sistemacontrolefinanceiro.model.Usuario;
import com.example.sistemacontrolefinanceiro.service.UsuarioService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.yaml.snakeyaml.events.Event;

@RestController
@RequestMapping("/usuarios")
@RequiredArgsConstructor
public class UsuarioController {

    private final UsuarioService usuarioService;
    private final UsuarioMapper usuarioMapper;

    @PostMapping("/cadastrar")
    @ResponseStatus(HttpStatus.CREATED)
    public UsuarioResponseDTO cadastrarUsuario(
            @Valid @RequestBody UsuarioRequestDTO dto) {
        Usuario usuario = usuarioMapper.toEntity(dto);
        Usuario salvo = usuarioService.cadastrarUsuario(usuario);

        return usuarioMapper.toResponse(salvo);
    }

    @PostMapping("/login")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public TokenResponseDTO login(
            @Valid @RequestBody LoginRequestDTO dto) {
        return usuarioService.loginUsuario(dto);
    }


    @PutMapping("/atualizar")
    public UsuarioResponseDTO atualizarUsuario(
            @Valid @RequestBody UsuarioRequestDTO dto) {

        Usuario usuario = usuarioMapper.toEntity(dto);

        Usuario atualizado = usuarioService.atualizarUsuario(usuario);

        return usuarioMapper.toResponse(atualizado);
    }

    @GetMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public UsuarioResponseDTO buscarUsuarioPorId(
            @PathVariable Long id) {
        Usuario usuario = usuarioService.listarUsuarioPorId(id);
        return usuarioMapper.toResponse(usuario);
    }

    @DeleteMapping("/deletar/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deletarUsuario(
            @PathVariable Long id) {
        usuarioService.deletarUsuario(id);
    }
}
