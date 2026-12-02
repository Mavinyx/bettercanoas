package br.gov.rs.canoas.bettercanoas.domain.coleta;

import jakarta.persistence.*;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "semana")
@Getter
@Setter
@NoArgsConstructor
@EqualsAndHashCode(of = "id")
public class Semana {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, unique = true, length = 10)
    private String nome;

    @Column(nullable = false, unique = true)
    private Short ordem;
}
