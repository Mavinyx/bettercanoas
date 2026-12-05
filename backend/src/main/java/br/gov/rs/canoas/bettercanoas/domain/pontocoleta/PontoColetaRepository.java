package br.gov.rs.canoas.bettercanoas.domain.pontocoleta;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface PontoColetaRepository extends JpaRepository<PontoColeta, Integer> {

    @EntityGraph(attributePaths = {"bairro", "contato", "bairrosProximos", "materiaisAceitos"})
    Optional<PontoColeta> findBySlug(String slug);

    @Query("""
            SELECT DISTINCT p FROM PontoColeta p
            LEFT JOIN FETCH p.bairro b
            LEFT JOIN FETCH p.contato
            LEFT JOIN FETCH p.bairrosProximos
            LEFT JOIN FETCH p.materiaisAceitos
            WHERE (:bairroSlug IS NULL OR b.slug = :bairroSlug OR EXISTS (
                SELECT 1 FROM p.bairrosProximos bp WHERE bp.slug = :bairroSlug
            ))
            AND (:materialSlug IS NULL OR EXISTS (
                SELECT 1 FROM p.materiaisAceitos m WHERE m.slug = :materialSlug
            ))
            ORDER BY p.id
            """)
    List<PontoColeta> findAllFiltered(
            @Param("bairroSlug") String bairroSlug,
            @Param("materialSlug") String materialSlug
    );
}
