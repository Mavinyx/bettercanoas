package br.gov.rs.canoas.bettercanoas.domain.inimigo;

import br.gov.rs.canoas.bettercanoas.domain.bairro.Bairro;
import br.gov.rs.canoas.bettercanoas.domain.report.DenunciaLixo;
import br.gov.rs.canoas.bettercanoas.domain.status.StatusInimigo;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Entity
@Table(name = "inimigo")
public class Inimigo {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Setter
    private Integer id;

    @Column(nullable = false)
    @Setter
    private String nome;

    @Column(name = "hp_max", nullable = false)
    private Integer hpMax;

    @Column(name = "hp_atual", nullable = false)
    private Integer hpAtual;

    @ManyToOne
    @JoinColumn(name = "bairro_id")
    @Setter
    private Bairro bairro;

    @Column(name = "status_id", nullable = false)
    private StatusInimigo status;

    @OneToMany(mappedBy = "inimigo")
    @Setter
    private List<DenunciaLixo> denunciaLixoList = new ArrayList<>();

    protected Inimigo() {
    }

    public Inimigo(String nome, Integer hpMax, Integer hpAtual, StatusInimigo status, Bairro bairro) {
        this.nome = nome;
        this.hpMax = hpMax;
        this.hpAtual = hpAtual;
        this.status = status;
        this.bairro = bairro;
        validarInvariantes();
    }

    public void receberDano(Integer dano) {
        validarInvariantes();
        if (dano == null || dano < 0) {
            throw new IllegalArgumentException("Dano não pode ser nulo ou negativo");
        }

        this.hpAtual = Math.max(0, this.hpAtual - dano);
        if (this.hpAtual == 0) {
            this.status = StatusInimigo.DERROTADO;
        }
    }

    @PrePersist
    @PreUpdate
    public void validarInvariantes() {
        if (hpMax == null || hpMax <= 0) {
            throw new IllegalArgumentException("hpMax deve ser maior que zero");
        }
        if (hpAtual == null || hpAtual < 0 || hpAtual > hpMax) {
            throw new IllegalArgumentException("hpAtual deve estar entre 0 e hpMax");
        }
        if (status == null) {
            throw new IllegalArgumentException("status do inimigo não pode ser nulo");
        }
        if (hpAtual == 0 && status != StatusInimigo.DERROTADO) {
            throw new IllegalArgumentException("Inimigo com hpAtual zero deve estar DERROTADO");
        }
        if (hpAtual > 0 && status == StatusInimigo.DERROTADO) {
            throw new IllegalArgumentException("Inimigo com hpAtual positivo não pode estar DERROTADO");
        }
    }
}