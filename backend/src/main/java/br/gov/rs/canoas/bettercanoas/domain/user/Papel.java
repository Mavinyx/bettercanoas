package br.gov.rs.canoas.bettercanoas.domain.user;

import jakarta.persistence.*;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "papel")
@Getter
@Setter
@NoArgsConstructor
@EqualsAndHashCode(of = "id")
public class Papel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, unique = true, length = 100)
    private String nome;

    public Papel(String nome) {
        this.nome = nome;
    }
}
