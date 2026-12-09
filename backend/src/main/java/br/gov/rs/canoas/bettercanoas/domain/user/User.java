package br.gov.rs.canoas.bettercanoas.domain.user;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.jspecify.annotations.NonNull;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.Set;

@Table(name = "usuario")
@Entity(name = "Usuario")
@Getter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(of = "id")
public class User implements UserDetails {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 100)
    private String login;

    @Column(nullable = false, length = 255)
    private String senha;

    @Column(nullable = false)
    private Integer xp = 0;

    @Column(length = 100)
    private String nome;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
            name = "papel_usuario",
            joinColumns = @JoinColumn(name = "usuario_id"),
            inverseJoinColumns = @JoinColumn(name = "papel_id")
    )
    private Set<Papel> papeis = new LinkedHashSet<>();

    public User(String login, String senha, String nome, Set<Papel> papeis) {
        this.login = login;
        this.senha = senha;
        this.nome = nome;
        this.papeis = papeis != null ? new LinkedHashSet<>(papeis) : new LinkedHashSet<>();
    }

    @Override
    public @NonNull Collection<? extends GrantedAuthority> getAuthorities() {
        Set<String> authorities = new LinkedHashSet<>();
        if (papeis != null) {
            for (Papel papel : papeis) {
                authorities.add(papel.getNome());
            }
        }
        if (authorities.contains(Role.ADMIN.getAuthority())) {
            authorities.add(Role.INSPECTOR.getAuthority());
            authorities.add(Role.PLAYER.getAuthority());
        }
        if (authorities.contains(Role.INSPECTOR.getAuthority())) {
            authorities.add(Role.PLAYER.getAuthority());
        }
        if (authorities.isEmpty()) {
            authorities.add(Role.PLAYER.getAuthority());
        }
        return authorities.stream()
                .map(SimpleGrantedAuthority::new)
                .toList();
    }

    @Override
    public String getPassword() {
        return senha;
    }

    @Override
    public @NonNull String getUsername() {
        return login;
    }

    public void receberXp(Integer xp){
        this.xp = this.getXp() + xp;
    }

    public void alterarPapeis(Set<Papel> novosPapeis) {
        Set<Papel> copia = novosPapeis != null ? new LinkedHashSet<>(novosPapeis) : new LinkedHashSet<>();
        try {
            this.papeis.clear();
            this.papeis.addAll(copia);
        } catch (UnsupportedOperationException ex) {
            this.papeis = copia;
        }
    }
}