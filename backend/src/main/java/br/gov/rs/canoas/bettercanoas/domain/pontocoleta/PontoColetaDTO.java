package br.gov.rs.canoas.bettercanoas.domain.pontocoleta;

import br.gov.rs.canoas.bettercanoas.domain.bairro.Bairro;
import br.gov.rs.canoas.bettercanoas.domain.material.Material;

import java.util.List;

/**
 * DTO público de leitura para um {@link PontoColeta}.
 */
public record PontoColetaDTO(
        Integer id,
        String slug,
        String nome,
        String endereco,
        String horario,
        String observacoes,
        String urlImagem,
        double latitude,
        double longitude,
        BairroResumoDTO bairro,
        List<String> bairrosProximos,
        List<String> materiaisAceitos,
        ContatoDTO contato
) {
    public record BairroResumoDTO(String slug, String nome) {
        public static BairroResumoDTO fromEntity(Bairro bairro) {
            return new BairroResumoDTO(bairro.getSlug(), bairro.getNome());
        }
    }

    public record ContatoDTO(String email, String telefone, String instagram) {
        public static ContatoDTO fromEntity(Contato contato) {
            return new ContatoDTO(contato.getEmail(), contato.getTelefone(), contato.getInstagram());
        }
    }

    public static PontoColetaDTO fromEntity(PontoColeta ponto) {
        return new PontoColetaDTO(
                ponto.getId(),
                ponto.getSlug(),
                ponto.getNome(),
                ponto.getEndereco(),
                ponto.getHorario(),
                ponto.getObservacoes(),
                ponto.getUrlImagem(),
                ponto.getCoordenadas().getY(),
                ponto.getCoordenadas().getX(),
                BairroResumoDTO.fromEntity(ponto.getBairro()),
                ponto.getBairrosProximos().stream().map(Bairro::getSlug).toList(),
                ponto.getMateriaisAceitos().stream().map(Material::getSlug).toList(),
                ContatoDTO.fromEntity(ponto.getContato())
        );
    }
}
