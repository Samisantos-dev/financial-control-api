package com.example.sistemacontrolefinanceiro.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import jakarta.validation.groups.Default;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UsuarioRequestDTO {


    //Estudar isso
    @NotNull(groups = CadastroOuAtualizacao.class)
    @NotBlank(groups = CadastroOuAtualizacao.class)
    private String nome;

    @NotNull
    @NotBlank
    @Email
    private String email;

    @NotNull
    @NotBlank
    @Size(min = 8, message = "A senha deve ter no mínimo 8 caracteres")
    private String senha;

    public interface CadastroOuAtualizacao extends Default {
    }
}
