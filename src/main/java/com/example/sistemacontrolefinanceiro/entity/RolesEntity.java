package com.example.sistemacontrolefinanceiro.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.jspecify.annotations.Nullable;
import org.springframework.security.core.GrantedAuthority;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor

@Entity
public class RolesEntity implements GrantedAuthority {

    @Id
    private Long id;
    private String nome;

    @Override
    public @Nullable String getAuthority() {
        return nome;
    }
}
