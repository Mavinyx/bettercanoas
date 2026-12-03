package br.gov.rs.canoas.bettercanoas.domain.user;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PapelRepository extends JpaRepository<Papel, Integer> {
    Optional<Papel> findByNome(String nome);
}
