package com.example.sistemacontrolefinanceiro.repository;

import com.example.sistemacontrolefinanceiro.model.Receita;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface ReceitaRepository extends JpaRepository<Receita, Long> {

    Optional<Receita> findByIdAndUsuarioId(Long id, Long usuarioId);
    List<Receita> findByUsuarioId(Long usuarioId);

    @Query("SELECT COALESCE(SUM(r.valor), 0) FROM Receita r WHERE r.usuario.id = :usuarioId")
    BigDecimal somarValoresPorUsuarioId(@Param("usuarioId") Long usuarioId);

    @Query("""
            SELECT COALESCE(SUM(r.valor), 0)
            FROM Receita r
            WHERE r.usuario.id = :usuarioId
              AND r.data >= :inicio
              AND r.data < :fim
            """)
    BigDecimal somarValoresPorUsuarioIdNoPeriodo(
            @Param("usuarioId") Long usuarioId,
            @Param("inicio") LocalDate inicio,
            @Param("fim") LocalDate fim);
}


