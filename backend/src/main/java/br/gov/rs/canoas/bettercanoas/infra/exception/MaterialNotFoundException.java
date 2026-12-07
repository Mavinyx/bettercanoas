package br.gov.rs.canoas.bettercanoas.infra.exception;

public class MaterialNotFoundException extends RuntimeException {
    public MaterialNotFoundException(String slug) {
        super("Material não encontrado para o slug: " + slug);
    }
}
