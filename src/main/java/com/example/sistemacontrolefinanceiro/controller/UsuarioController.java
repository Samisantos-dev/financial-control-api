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
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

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

    @GetMapping("/me")
    public UsuarioResponseDTO usuarioAutenticado() {
        return usuarioMapper.toResponse(usuarioService.buscarUsuarioAutenticado());
    }

    @PutMapping("/atualizar")
    public ResponseEntity<UsuarioResponseDTO> atualizar(
            @Valid @RequestBody UsuarioRequestDTO dados) {
        return ResponseEntity.ok(usuarioService.atualizarUsuario(dados));
    }

    @DeleteMapping({"/deletar/{id}", "/{id}"})
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deletarUsuario(
            @PathVariable("id") Long id) {
        usuarioService.deletarUsuario(id);
    }
}
