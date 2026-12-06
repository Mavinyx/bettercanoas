package br.gov.rs.canoas.bettercanoas.domain.bairro;

import br.gov.rs.canoas.bettercanoas.domain.inimigo.Inimigo;
import br.gov.rs.canoas.bettercanoas.domain.inimigo.InimigoDTO;
import br.gov.rs.canoas.bettercanoas.domain.regiao.Regiao;
import br.gov.rs.canoas.bettercanoas.domain.regiao.RegiaoDTO;

/**
 * Representação de um {@link Bairro} com seu {@link Inimigo} para os endpoints autenticados de denúncias.
 */
public record BairroReportDTO(
        Long id,
        String codigoIbge,
        String nome,
        RegiaoDTO regiao,
        InimigoDTO inimigo
) {
    public static BairroReportDTO fromEntity(Bairro bairro, Inimigo inimigo, Regiao regiao) {
        return new BairroReportDTO(
                bairro.getId(),
                bairro.getCodigoIbge(),
                bairro.getNome(),
                RegiaoDTO.fromEntity(regiao),
                InimigoDTO.fromEntity(inimigo)
        );
    }
}
