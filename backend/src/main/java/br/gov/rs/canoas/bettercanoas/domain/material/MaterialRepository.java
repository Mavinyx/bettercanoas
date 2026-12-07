package br.gov.rs.canoas.bettercanoas.domain.material;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface MaterialRepository extends JpaRepository<Material, Integer> {

    @EntityGraph(attributePaths = "palavrasChave")
    List<Material> findAllByOrderByNomeAsc();

    @EntityGraph(attributePaths = "palavrasChave")
    Optional<Material> findBySlug(String slug);
}
