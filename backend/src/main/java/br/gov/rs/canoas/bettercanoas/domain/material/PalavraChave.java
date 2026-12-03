package br.gov.rs.canoas.bettercanoas.domain.material;

import jakarta.persistence.*;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "palavra_chave")
@Getter
@Setter
@NoArgsConstructor
@EqualsAndHashCode(of = "nome")
public class PalavraChave {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, unique = true, length = 100)
    private String nome;
}
