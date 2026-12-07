package toubani.badr.beneficiaryservice.web;

import org.axonframework.commandhandling.CommandExecutionException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;
import java.util.Map;
import java.util.concurrent.CompletionException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(CommandExecutionException.class)
    public ResponseEntity<Map<String, String>> onCommandError(CommandExecutionException e) {
        return error(HttpStatus.BAD_REQUEST, e.getMessage());
    }

    @ExceptionHandler(CompletionException.class)
    public ResponseEntity<Map<String, String>> onQueryError(CompletionException e) {
        Throwable cause = e.getCause() != null ? e.getCause() : e;
        return error(HttpStatus.NOT_FOUND, cause.getMessage());
    }

    private ResponseEntity<Map<String, String>> error(HttpStatus status, String message) {
        return ResponseEntity.status(status).body(Map.of(
                "status", String.valueOf(status.value()),
                "message", message == null ? "Erreur" : message,
                "timestamp", Instant.now().toString()));
    }
}
