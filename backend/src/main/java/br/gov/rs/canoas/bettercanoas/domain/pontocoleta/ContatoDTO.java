package br.gov.rs.canoas.bettercanoas.domain.pontocoleta;

/**
 * DTO público para os canais de {@link Contato} de um ponto de coleta.
 */
public record ContatoDTO(String email, String telefone, String instagram) {
    public static ContatoDTO fromEntity(Contato contato) {
        return new ContatoDTO(contato.getEmail(), contato.getTelefone(), contato.getInstagram());
    }
}
