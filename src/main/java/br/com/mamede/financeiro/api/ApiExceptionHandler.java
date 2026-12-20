package br.com.mamede.financeiro.api;

import br.com.mamede.financeiro.exception.RecursoNaoEncontradoException;
import br.com.mamede.financeiro.exception.RegraNegocioException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import java.time.Instant;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class ApiExceptionHandler {

    public record ApiError(Instant timestamp, int status, String erro, String mensagem,
                           String path, Map<String, String> campos) {
    }

    @ExceptionHandler(RecursoNaoEncontradoException.class)
    ResponseEntity<ApiError> naoEncontrado(RecursoNaoEncontradoException ex,
                                           HttpServletRequest request) {
        return responder(HttpStatus.NOT_FOUND, ex.getMessage(), request, Map.of());
    }

    @ExceptionHandler(RegraNegocioException.class)
    ResponseEntity<ApiError> regraNegocio(RegraNegocioException ex,
                                          HttpServletRequest request) {
        return responder(HttpStatus.UNPROCESSABLE_ENTITY, ex.getMessage(), request, Map.of());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<ApiError> validacao(MethodArgumentNotValidException ex,
                                       HttpServletRequest request) {
        Map<String, String> campos = ex.getBindingResult().getFieldErrors().stream()
                .collect(Collectors.toMap(
                        erro -> erro.getField(),
                        erro -> erro.getDefaultMessage() == null ? "valor inválido" : erro.getDefaultMessage(),
                        (primeira, segunda) -> primeira));
        return responder(HttpStatus.BAD_REQUEST, "Dados inválidos.", request, campos);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    ResponseEntity<ApiError> parametroInvalido(ConstraintViolationException ex,
                                               HttpServletRequest request) {
        return responder(HttpStatus.BAD_REQUEST, ex.getMessage(), request, Map.of());
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    ResponseEntity<ApiError> conflito(HttpServletRequest request) {
        return responder(HttpStatus.CONFLICT,
                "Operação viola uma restrição de integridade dos dados.", request, Map.of());
    }

    private ResponseEntity<ApiError> responder(HttpStatus status, String mensagem,
                                               HttpServletRequest request,
                                               Map<String, String> campos) {
        ApiError erro = new ApiError(Instant.now(), status.value(), status.getReasonPhrase(),
                mensagem, request.getRequestURI(), campos);
        return ResponseEntity.status(status).body(erro);
    }
}
