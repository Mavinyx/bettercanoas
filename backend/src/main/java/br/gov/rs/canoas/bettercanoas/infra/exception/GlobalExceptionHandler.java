package br.gov.rs.canoas.bettercanoas.infra.exception;

import br.gov.rs.canoas.bettercanoas.services.AiAnalysisService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(InimigoNotFoundException.class)
    public ResponseEntity<ApiErrorDTO> handleInimigoNotFound(InimigoNotFoundException ex) {
        ApiErrorDTO erro = new ApiErrorDTO(
                HttpStatus.NOT_FOUND.value(),
                "Inimigo não encontrado",
                ex.getMessage()
        );
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(erro);
    }

    @ExceptionHandler(BairroNotFoundException.class)
    public ResponseEntity<ApiErrorDTO> handleBairroNotFound(BairroNotFoundException ex){
        ApiErrorDTO erro = new ApiErrorDTO(
                HttpStatus.NOT_FOUND.value(),
                "Bairro não encontrado",
                ex.getMessage()
        );
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(erro);
    }

    @ExceptionHandler(PontoColetaNotFoundException.class)
    public ResponseEntity<ApiErrorDTO> handlePontoColetaNotFound(PontoColetaNotFoundException ex) {
        ApiErrorDTO erro = new ApiErrorDTO(
                HttpStatus.NOT_FOUND.value(),
                "Ponto de coleta não encontrado",
                ex.getMessage()
        );
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(erro);
    }

    @ExceptionHandler(CoordenadaForaDeCanoasException.class)
    public ResponseEntity<ApiErrorDTO> handleCoordenadaForaDeCanoas(CoordenadaForaDeCanoasException ex) {
        ApiErrorDTO erro = new ApiErrorDTO(
                HttpStatus.BAD_REQUEST.value(),
                "Coordenada fora de Canoas",
                ex.getMessage()
        );
        return ResponseEntity.badRequest().body(erro);
    }

    @ExceptionHandler(AiAnalysisService.AiUnavailableException.class)
    public ResponseEntity<ApiErrorDTO> handleAiUnavailable(AiAnalysisService.AiUnavailableException ex) {
        ApiErrorDTO erro = new ApiErrorDTO(
                HttpStatus.SERVICE_UNAVAILABLE.value(),
                "Serviço de IA indisponível",
                ex.getMessage() != null ? ex.getMessage() : "Não foi possível validar a imagem no momento. Tente novamente em instantes."
        );
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(erro);
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<ApiErrorDTO> handleMaxUploadSizeExceeded(MaxUploadSizeExceededException ex) {
        ApiErrorDTO erro = new ApiErrorDTO(
                HttpStatus.CONTENT_TOO_LARGE.value(),
                "Arquivo muito grande",
                "A imagem enviada excede o tamanho máximo permitido (15 MB)."
        );
        return ResponseEntity.status(HttpStatus.CONTENT_TOO_LARGE).body(erro);
    }

    @ExceptionHandler({IllegalArgumentException.class, IllegalStateException.class})
    public ResponseEntity<ApiErrorDTO> handleRegrasDeNegocio(RuntimeException ex) {
        ApiErrorDTO erro = new ApiErrorDTO(
                HttpStatus.BAD_REQUEST.value(),
                "Requisição inválida",
                ex.getMessage()
        );
        return ResponseEntity.badRequest().body(erro);
    }
}