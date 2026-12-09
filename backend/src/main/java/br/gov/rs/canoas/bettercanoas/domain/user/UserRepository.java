package br.gov.rs.canoas.bettercanoas.domain.user;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.List;

public interface UserRepository extends JpaRepository<User, Long>, JpaSpecificationExecutor<User> {
    UserDetails findByLogin(String login);
    boolean existsByLogin(String login);
    List<User> findTop5ByOrderByXpDesc();
}