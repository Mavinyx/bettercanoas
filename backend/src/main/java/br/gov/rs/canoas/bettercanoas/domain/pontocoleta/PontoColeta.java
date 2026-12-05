package br.gov.rs.canoas.bettercanoas.domain.pontocoleta;

import br.gov.rs.canoas.bettercanoas.domain.bairro.Bairro;
import br.gov.rs.canoas.bettercanoas.domain.material.Material;
import jakarta.persistence.*;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.locationtech.jts.geom.Point;

import java.util.LinkedHashSet;
import java.util.Set;

@Entity
@Table(name = "ponto_coleta")
@Getter
@Setter
@NoArgsConstructor
@EqualsAndHashCode(of = "id")
public class PontoColeta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, unique = true, length = 100)
    private String slug;

    @Column(nullable = false, length = 100)
    private String nome;

    @Column(name = "coordenadas", columnDefinition = "geometry(Point, 4326)", nullable = false)
    private Point coordenadas;

    @Column(name = "url_imagem", nullable = false, length = 255)
    private String urlImagem;

    @Column(length = 300)
    private String observacoes;

    @Column(nullable = false, length = 255)
    private String endereco;

    @Column(nullable = false, length = 255)
    private String horario;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "bairro_id", nullable = false)
    private Bairro bairro;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "contato_id", nullable = false)
    private Contato contato;

    @ManyToMany
    @JoinTable(
            name = "bairros_proximos",
            joinColumns = @JoinColumn(name = "ponto_coleta_id"),
            inverseJoinColumns = @JoinColumn(name = "bairro_id")
    )
    private Set<Bairro> bairrosProximos = new LinkedHashSet<>();

    @ManyToMany
    @JoinTable(
            name = "material_ponto",
            joinColumns = @JoinColumn(name = "ponto_coleta_id"),
            inverseJoinColumns = @JoinColumn(name = "material_id")
    )
    private Set<Material> materiaisAceitos = new LinkedHashSet<>();
}
