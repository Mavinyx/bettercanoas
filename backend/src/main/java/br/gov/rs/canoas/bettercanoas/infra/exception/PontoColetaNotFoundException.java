package br.gov.rs.canoas.bettercanoas.infra.exception;

/**
 * Exceção lançada quando um {@code PontoColeta} não é encontrado pelo seu identificador público.
 */
public class PontoColetaNotFoundException extends RuntimeException {
    public PontoColetaNotFoundException(String slug) {
        super("Ponto de coleta com slug '" + slug + "' não encontrado.");
    }
}
