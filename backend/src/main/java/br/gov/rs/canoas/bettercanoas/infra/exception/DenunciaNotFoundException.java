package br.gov.rs.canoas.bettercanoas.infra.exception;

public class DenunciaNotFoundException extends RuntimeException {
    public DenunciaNotFoundException(Long id) {
        super("Denúncia não encontrada para o id: " + id);
    }
}
