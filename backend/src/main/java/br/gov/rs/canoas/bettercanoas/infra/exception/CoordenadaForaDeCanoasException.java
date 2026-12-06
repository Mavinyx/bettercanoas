package br.gov.rs.canoas.bettercanoas.infra.exception;

public class CoordenadaForaDeCanoasException extends RuntimeException {
    public CoordenadaForaDeCanoasException(double latitude, double longitude) {
        super(String.format(
                "As coordenadas informadas (latitude: %s, longitude: %s) estão fora dos limites municipais de Canoas.",
                latitude, longitude
        ));
    }
}
