package br.gov.rs.canoas.bettercanoas.domain.material;

import jakarta.persistence.*;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.LinkedHashSet;
import java.util.Set;

@Entity
@Table(name = "material")
@Getter
@Setter
@NoArgsConstructor
@EqualsAndHashCode(of = "id")
public class Material {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, unique = true, length = 100)
    private String slug;

    @Column(nullable = false, length = 100)
    private String nome;

    @Column(nullable = false, length = 100)
    private String origem;

    @Column(nullable = false, length = 100)
    private String composicao;

    @Column(name = "url_imagem", length = 150)
    private String urlImagem;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String orientacao;

    @Column(name = "cor_lixeira", nullable = false, length = 50)
    private String corLixeira;

    @Column(name = "cor_hex", nullable = false, length = 7, columnDefinition = "CHAR(7)")
    private String corHex;

    @ManyToMany
    @JoinTable(
            name = "material_palavra",
            joinColumns = @JoinColumn(name = "material_id"),
            inverseJoinColumns = @JoinColumn(name = "palavra_chave_id")
    )
    private Set<PalavraChave> palavrasChave = new LinkedHashSet<>();
}
