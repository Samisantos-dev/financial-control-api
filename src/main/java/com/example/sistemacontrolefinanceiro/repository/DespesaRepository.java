package com.example.sistemacontrolefinanceiro.repository;

import com.example.sistemacontrolefinanceiro.model.Despesa;
import com.example.sistemacontrolefinanceiro.enums.CategoriaEnum;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface DespesaRepository extends JpaRepository<Despesa, Long> {

    List<Despesa> findByUsuarioId(Long usuarioId);
    Optional<Despesa> findByIdAndUsuarioId(Long id, Long usuarioId);

    // Soma as despesas do usuário; COALESCE retorna zero quando não há despesas.
    @Query("SELECT COALESCE(SUM(d.valor), 0) FROM Despesa d WHERE d.usuario.id = :usuarioId")
    BigDecimal somarValoresPorUsuarioId(@Param("usuarioId") Long usuarioId);

    @Query("""
            SELECT COALESCE(SUM(d.valor), 0)
            FROM Despesa d
            WHERE d.usuario.id = :usuarioId
              AND d.data >= :inicio
              AND d.data < :fim
            """)
    BigDecimal somarValoresPorUsuarioIdNoPeriodo(
            @Param("usuarioId") Long usuarioId,
            @Param("inicio") LocalDate inicio,
            @Param("fim") LocalDate fim);

    @Query("""
            SELECT COALESCE(SUM(d.valor), 0)
            FROM Despesa d
            WHERE d.usuario.id = :usuarioId
              AND d.categoriaEnum = :categoria
              AND d.data >= :inicio
              AND d.data < :fim
            """)
    BigDecimal somarValoresPorUsuarioCategoriaNoPeriodo(
            @Param("usuarioId") Long usuarioId,
            @Param("categoria") CategoriaEnum categoria,
            @Param("inicio") LocalDate inicio,
            @Param("fim") LocalDate fim);
}