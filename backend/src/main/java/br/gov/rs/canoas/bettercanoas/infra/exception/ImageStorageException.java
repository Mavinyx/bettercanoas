package br.gov.rs.canoas.bettercanoas.infra.exception;

/**
 * Exceção lançada quando ocorre falha ao armazenar ou manipular arquivos de imagem.
 */
public class ImageStorageException extends RuntimeException {
    public ImageStorageException(String message, Throwable cause) {
        super(message, cause);
    }
}
