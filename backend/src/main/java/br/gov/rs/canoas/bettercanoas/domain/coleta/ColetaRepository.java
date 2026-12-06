package br.gov.rs.canoas.bettercanoas.domain.coleta;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ColetaRepository extends JpaRepository<Coleta, Integer> {

    @Query("""
            SELECT c FROM Coleta c
            JOIN FETCH c.tipoColeta
            JOIN FETCH c.semana s
            JOIN FETCH c.turno t
            JOIN FETCH c.bairro
            ORDER BY s.ordem ASC, t.ordem ASC
            """)
    List<Coleta> findAllWithDetailsOrdered();

    @Query("""
            SELECT c FROM Coleta c
            JOIN FETCH c.tipoColeta
            JOIN FETCH c.semana s
            JOIN FETCH c.turno t
            WHERE c.bairro.id = :bairroId
            ORDER BY s.ordem ASC, t.ordem ASC
            """)
    List<Coleta> findByBairroIdWithDetailsOrdered(@Param("bairroId") Long bairroId);
}
