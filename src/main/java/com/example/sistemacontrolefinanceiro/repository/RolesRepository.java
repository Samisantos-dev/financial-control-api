package com.example.sistemacontrolefinanceiro.repository;

import com.example.sistemacontrolefinanceiro.entity.RolesEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RolesRepository extends JpaRepository<RolesEntity, Integer> {
}
