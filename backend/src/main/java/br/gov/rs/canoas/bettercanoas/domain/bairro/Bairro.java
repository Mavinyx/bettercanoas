package br.gov.rs.canoas.bettercanoas.domain.bairro;

import br.gov.rs.canoas.bettercanoas.domain.regiao.Regiao;
import jakarta.persistence.*;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.locationtech.jts.geom.MultiPolygon;

@Entity
@Table(name = "bairro")
@Getter
@Setter
@NoArgsConstructor
@EqualsAndHashCode(of = "id")
public class Bairro {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 100)
    private String slug;

    @Column(nullable = false, length = 100)
    private String nome;

    @Column(name = "codigo_ibge", unique = true, length = 20)
    private String codigoIbge;

    @Column(name = "poligono", columnDefinition = "geometry(MultiPolygon, 4326)", nullable = false)
    private MultiPolygon poligono;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "regiao_id")
    private Regiao regiao;
}