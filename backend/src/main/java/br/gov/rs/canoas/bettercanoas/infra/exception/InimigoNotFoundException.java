package br.gov.rs.canoas.bettercanoas.infra.exception;

public class InimigoNotFoundException extends RuntimeException {
    public InimigoNotFoundException(Long id) {
        super("Inimigo não encontrado para o ID: " + id);
    }

    private InimigoNotFoundException(String message) {
        super(message);
    }

    public static InimigoNotFoundException forBairro(Long bairroId) {
        return new InimigoNotFoundException("Inimigo não encontrado para o bairro ID: " + bairroId);
    }
}
