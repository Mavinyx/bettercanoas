package br.gov.rs.canoas.bettercanoas.infra.exception;

/**
 * Exceção lançada quando uma coordenada informada está fora dos limites de Canoas.
 */
public class CoordenadaForaDeCanoasException extends RuntimeException {
    public CoordenadaForaDeCanoasException() {
        super("As coordenadas informadas estão fora dos limites do município de Canoas.");
    }
}
