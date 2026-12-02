package br.gov.rs.canoas.bettercanoas.domain.pontocoleta;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PontoColetaRepository extends JpaRepository<PontoColeta, Integer> {
    Optional<PontoColeta> findBySlug(String slug);
}
