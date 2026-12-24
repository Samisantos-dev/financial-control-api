package com.example.sistemacontrolefinanceiro.repository;

import com.example.sistemacontrolefinanceiro.enums.CategoriaEnum;
import com.example.sistemacontrolefinanceiro.model.Orcamento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface OrcamentoRepository extends JpaRepository<Orcamento, Long> {

    boolean existsByUsuarioIdAndCategoriaEnumAndMes(
            Long usuarioId, CategoriaEnum categoriaEnum, String mes);

    List<Orcamento> findByUsuarioIdAndMesOrderByCategoriaEnumAsc(Long usuarioId, String mes);

    Optional<Orcamento> findByIdAndUsuarioId(Long id, Long usuarioId);
}
