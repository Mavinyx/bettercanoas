package br.gov.rs.canoas.bettercanoas.domain.regiao;

public record RegiaoDTO(String nome) {
    public static RegiaoDTO fromEntity(Regiao regiao){
        return new RegiaoDTO(regiao.getNome());
    }
}
