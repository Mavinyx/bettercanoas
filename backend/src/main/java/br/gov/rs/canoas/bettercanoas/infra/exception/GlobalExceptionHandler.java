package br.gov.rs.canoas.bettercanoas.infra.exception;

import br.gov.rs.canoas.bettercanoas.services.AiAnalysisService;
import jakarta.persistence.PersistenceException;
import jakarta.validation.ConstraintViolationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.BindException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.support.MissingServletRequestPartException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.stream.Collectors;
import java.util.stream.Stream;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(InimigoNotFoundException.class)
    public ResponseEntity<ApiErrorDTO> handleInimigoNotFound(InimigoNotFoundException ex) {
        return buildError(HttpStatus.NOT_FOUND, "Inimigo não encontrado", ex.getMessage());
    }

    @ExceptionHandler(BairroNotFoundException.class)
    public ResponseEntity<ApiErrorDTO> handleBairroNotFound(BairroNotFoundException ex) {
        return buildError(HttpStatus.NOT_FOUND, "Bairro não encontrado", ex.getMessage());
    }

    @ExceptionHandler(PontoColetaNotFoundException.class)
    public ResponseEntity<ApiErrorDTO> handlePontoColetaNotFound(PontoColetaNotFoundException ex) {
        return buildError(HttpStatus.NOT_FOUND, "Ponto de coleta não encontrado", ex.getMessage());
    }

    @ExceptionHandler(MaterialNotFoundException.class)
    public ResponseEntity<ApiErrorDTO> handleMaterialNotFound(MaterialNotFoundException ex) {
        return buildError(HttpStatus.NOT_FOUND, "Material não encontrado", ex.getMessage());
    }

    @ExceptionHandler(DenunciaNotFoundException.class)
    public ResponseEntity<ApiErrorDTO> handleDenunciaNotFound(DenunciaNotFoundException ex) {
        return buildError(HttpStatus.NOT_FOUND, "Denúncia não encontrada", ex.getMessage());
    }

    @ExceptionHandler(UsuarioNotFoundException.class)
    public ResponseEntity<ApiErrorDTO> handleUsuarioNotFound(UsuarioNotFoundException ex) {
        return buildError(HttpStatus.NOT_FOUND, "Usuário não encontrado", ex.getMessage());
    }

    @ExceptionHandler(CoordenadaForaDeCanoasException.class)
    public ResponseEntity<ApiErrorDTO> handleCoordenadaForaDeCanoas(CoordenadaForaDeCanoasException ex) {
        return buildError(HttpStatus.UNPROCESSABLE_CONTENT, "Coordenada fora de Canoas", ex.getMessage());
    }

    @ExceptionHandler(AiAnalysisService.AiUnavailableException.class)
    public ResponseEntity<ApiErrorDTO> handleAiUnavailable(AiAnalysisService.AiUnavailableException ex) {
        String mensagem = ex.getMessage() != null && !ex.getMessage().isBlank()
                ? ex.getMessage()
                : "Não foi possível validar a imagem no momento. Tente novamente em instantes.";
        return buildError(HttpStatus.SERVICE_UNAVAILABLE, "Serviço de IA indisponível", mensagem);
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<ApiErrorDTO> handleMaxUploadSizeExceeded(MaxUploadSizeExceededException ex) {
        return buildError(
                HttpStatus.CONTENT_TOO_LARGE,
                "Arquivo muito grande",
                "A imagem enviada excede o tamanho máximo permitido (15 MB)."
        );
    }

    @ExceptionHandler(ImageStorageException.class)
    public ResponseEntity<ApiErrorDTO> handleImageStorage(ImageStorageException ex) {
        log.error("Falha ao armazenar imagem", ex);
        return buildError(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Erro ao armazenar imagem",
                "Não foi possível armazenar a imagem enviada. Tente novamente mais tarde."
        );
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiErrorDTO> handleDataIntegrityViolation(DataIntegrityViolationException ex) {
        log.error("Violação de integridade de dados", ex);
        return buildError(
                HttpStatus.CONFLICT,
                "Conflito de dados",
                "A operação viola uma restrição de integridade dos dados."
        );
    }

    @ExceptionHandler({DataAccessException.class, PersistenceException.class})
    public ResponseEntity<ApiErrorDTO> handlePersistenceError(Exception ex) {
        log.error("Erro de persistência no banco de dados", ex);
        return buildError(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Erro de persistência",
                "Não foi possível concluir a operação no banco de dados. Tente novamente mais tarde."
        );
    }

    @ExceptionHandler(BindException.class)
    public ResponseEntity<ApiErrorDTO> handleValidation(BindException ex) {
        String details = Stream.concat(
                        ex.getBindingResult().getFieldErrors().stream()
                                .map(err -> err.getField() + ": " + err.getDefaultMessage()),
                        ex.getBindingResult().getGlobalErrors().stream()
                                .map(err -> err.getObjectName() + ": " + err.getDefaultMessage())
                )
                .collect(Collectors.joining("; "));
        String mensagem = details.isBlank() ? "Dados de entrada inválidos." : details;
        return buildError(HttpStatus.BAD_REQUEST, "Dados inválidos", mensagem);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ApiErrorDTO> handleConstraintViolation(ConstraintViolationException ex) {
        String details = ex.getConstraintViolations().stream()
                .map(v -> v.getPropertyPath() + ": " + v.getMessage())
                .collect(Collectors.joining("; "));
        String mensagem = details.isBlank() ? "Dados de entrada inválidos." : details;
        return buildError(HttpStatus.BAD_REQUEST, "Dados inválidos", mensagem);
    }

    @ExceptionHandler(HandlerMethodValidationException.class)
    public ResponseEntity<ApiErrorDTO> handleMethodValidation(HandlerMethodValidationException ex) {
        String details = ex.getParameterValidationResults().stream()
                .flatMap(result -> result.getResolvableErrors().stream()
                        .map(err -> {
                            String param = result.getMethodParameter().getParameterName();
                            return (param != null ? param + ": " : "") + err.getDefaultMessage();
                        }))
                .collect(Collectors.joining("; "));
        String mensagem = details.isBlank() ? "Dados de entrada inválidos." : details;
        return buildError(HttpStatus.BAD_REQUEST, "Dados inválidos", mensagem);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiErrorDTO> handleUnreadableMessage(HttpMessageNotReadableException ex) {
        return buildError(
                HttpStatus.BAD_REQUEST,
                "Requisição inválida",
                "Corpo da requisição inválido ou malformado."
        );
    }

    @ExceptionHandler({MissingServletRequestPartException.class, MissingServletRequestParameterException.class})
    public ResponseEntity<ApiErrorDTO> handleMissingRequestPart(Exception ex) {
        return buildError(
                HttpStatus.BAD_REQUEST,
                "Requisição inválida",
                "Parâmetro ou parte obrigatória da requisição ausente."
        );
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ApiErrorDTO> handleTypeMismatch(MethodArgumentTypeMismatchException ex) {
        return buildError(
                HttpStatus.BAD_REQUEST,
                "Requisição inválida",
                "Parâmetro '" + ex.getName() + "' com formato inválido."
        );
    }

    @ExceptionHandler({IllegalArgumentException.class, IllegalStateException.class})
    public ResponseEntity<ApiErrorDTO> handleRegrasDeNegocio(RuntimeException ex) {
        String mensagem = ex.getMessage() != null && !ex.getMessage().isBlank()
                ? ex.getMessage()
                : "Requisição inválida.";
        return buildError(HttpStatus.BAD_REQUEST, "Requisição inválida", mensagem);
    }

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ApiErrorDTO> handleAuthentication(AuthenticationException ex) {
        return buildError(
                HttpStatus.UNAUTHORIZED,
                "Não autorizado",
                "Credenciais inválidas ou autenticação necessária."
        );
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiErrorDTO> handleAccessDenied(AccessDeniedException ex) {
        return buildError(
                HttpStatus.FORBIDDEN,
                "Acesso negado",
                "Você não tem permissão para acessar este recurso."
        );
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ApiErrorDTO> handleMethodNotSupported(HttpRequestMethodNotSupportedException ex) {
        return buildError(
                HttpStatus.METHOD_NOT_ALLOWED,
                "Método não permitido",
                "Método HTTP não suportado para este endpoint."
        );
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ApiErrorDTO> handleNoResourceFound(NoResourceFoundException ex) {
        return buildError(
                HttpStatus.NOT_FOUND,
                "Recurso não encontrado",
                "O endpoint solicitado não existe."
        );
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiErrorDTO> handleUnexpected(Exception ex) {
        log.error("Erro interno inesperado", ex);
        return buildError(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Erro interno do servidor",
                "Ocorreu um erro interno inesperado. Tente novamente mais tarde."
        );
    }

    private ResponseEntity<ApiErrorDTO> buildError(HttpStatus status, String erro, String mensagem) {
        return ResponseEntity.status(status).body(new ApiErrorDTO(status.value(), erro, mensagem));
    }
}
