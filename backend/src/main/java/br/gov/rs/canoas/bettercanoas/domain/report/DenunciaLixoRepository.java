package br.gov.rs.canoas.bettercanoas.domain.report;

import br.gov.rs.canoas.bettercanoas.domain.status.StatusDenuncia;
import br.gov.rs.canoas.bettercanoas.domain.user.User;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface DenunciaLixoRepository extends JpaRepository<DenunciaLixo, Long>, JpaSpecificationExecutor<DenunciaLixo> {
    List<DenunciaLixo> findByUsuario(User usuario);

    long countByStatus(StatusDenuncia status);

    @Query("""
        SELECT d.categoria, COUNT(d)
        FROM DenunciaLixo d
        WHERE d.categoria IS NOT NULL
        GROUP BY d.categoria
        ORDER BY COUNT(d) DESC
        """)
    List<Object[]> countByCategoria();

    @Query("""
        SELECT b.id, b.nome, COUNT(d)
        FROM DenunciaLixo d
        JOIN d.inimigo i
        JOIN i.bairro b
        WHERE d.status = :status
        GROUP BY b.id, b.nome
        ORDER BY COUNT(d) DESC
        """)
    List<Object[]> countByBairroAndStatus(@Param("status") StatusDenuncia status, Pageable pageable);

    @Query(value = """
        SELECT * FROM denuncia_lixo
        WHERE ST_DWithin(
            CAST(coordenadas AS geography),
            CAST(ST_SetSRID(ST_MakePoint(:longitude, :latitude), 4326) AS geography),
            :raio
        )
        """, nativeQuery = true)
    List<DenunciaLixo> findByRaio(
            @Param("latitude") double latitude,
            @Param("longitude") double longitude,
            @Param("raio") double raio
    );

    @Query(value = """
        SELECT d.* FROM denuncia_lixo d
        INNER JOIN bairro b ON ST_Contains(b.poligono, d.coordenadas)
        WHERE b.id = :bairroId
        """, nativeQuery = true)
    List<DenunciaLixo> findByBairro(@Param("bairroId") Long bairroId);
}