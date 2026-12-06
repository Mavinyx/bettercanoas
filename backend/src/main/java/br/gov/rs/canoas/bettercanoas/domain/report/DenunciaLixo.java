package br.gov.rs.canoas.bettercanoas.domain.report;

import br.gov.rs.canoas.bettercanoas.domain.inimigo.Inimigo;
import br.gov.rs.canoas.bettercanoas.domain.status.StatusDenuncia;
import br.gov.rs.canoas.bettercanoas.domain.user.User;
import jakarta.persistence.*;
import lombok.Data;
import org.locationtech.jts.geom.Point;


import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "denuncia_lixo")
public class DenunciaLixo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "criado_em", nullable = false)
    private LocalDateTime criadoEm;

    // Endereço legível (ex: rua, bairro)
    @Column(length = 255)
    private String endereco;

    // Ponto espacial do PostGIS (SRID 4326 = GPS)
    @Column(columnDefinition = "geometry(Point, 4326)", nullable = false)
    private Point coordenadas;

    @Column(name = "status_lixo_id", nullable = false)
    private StatusDenuncia status;

    @Enumerated(EnumType.STRING)
    @Column(length = 50)
    private CategoriaLixo categoria;

    private Integer severidade;

    private Integer dano;

    @Column(name = "justificativa_ia", length = 500)
    private String justificativaIa;

    @Column(name = "caminho_imagem", length = 100)
    private String caminhoImagem;

    @ManyToOne
    @JoinColumn(name = "usuario_id", nullable = false)
    private User usuario;

    @ManyToOne
    @JoinColumn(name = "inimigo_id", nullable = true)
    private Inimigo inimigo;
}