package com.example.sistemacontrolefinanceiro.dto.requestDTO;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UsuarioRequestDTO {

        @NotBlank(message =  "nome obrigatorio")
        private String nome;

        @NotNull
        @NotBlank
        @Email
        private String email;

        @NotNull
        @NotBlank(message = "A senha é obrigatória")
        @Size(min = 8, message = "A senha deve ter no mínimo 8 caracteres")
        private String senha;

}
