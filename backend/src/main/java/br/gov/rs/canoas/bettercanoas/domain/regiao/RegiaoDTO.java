package br.gov.rs.canoas.bettercanoas.domain.regiao;

public record RegiaoDTO(String nome) {
    public static RegiaoDTO fromEntity(Regiao regiao){
        return regiao == null ? null : new RegiaoDTO(regiao.getNome());
    }
}
