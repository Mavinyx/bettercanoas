package br.gov.rs.canoas.bettercanoas.domain.bairro;

import br.gov.rs.canoas.bettercanoas.domain.inimigo.Inimigo;
import br.gov.rs.canoas.bettercanoas.domain.inimigo.InimigoDTO;
import br.gov.rs.canoas.bettercanoas.domain.regiao.Regiao;
import br.gov.rs.canoas.bettercanoas.domain.regiao.RegiaoDTO;

public record BairroDTO(
        Long id,
        String codigoIbge,
        String nome,
        RegiaoDTO regiao,
        InimigoDTO inimigo
) {
    public static BairroDTO fromEntity(Bairro bairro, Inimigo inimigo, Regiao regiao){
        return new BairroDTO(
                bairro.getId(),
                bairro.getCodigoIbge(),
                bairro.getNome(),
                RegiaoDTO.fromEntity(regiao),
                InimigoDTO.fromEntity(inimigo)
        );
    }
}
