package br.gov.rs.canoas.bettercanoas.infra.exception;

/**
 * Exceção lançada quando uma coordenada informada está fora dos limites de Canoas.
 */
public class CoordenadaForaDeCanoasException extends RuntimeException {
    public CoordenadaForaDeCanoasException() {
        super("As coordenadas informadas estão fora dos limites do município de Canoas.");
    }

    public CoordenadaForaDeCanoasException(double latitude, double longitude) {
        super(String.format(
                "As coordenadas informadas (latitude: %s, longitude: %s) estão fora dos limites municipais de Canoas.",
                latitude, longitude
        ));
    }
}
