package ma.enset.banking.beneficiary.controllers;

import ma.enset.banking.beneficiary.aggregates.InvalidRibException;
import ma.enset.banking.beneficiary.dto.ApiError;
import org.axonframework.commandhandling.CommandExecutionException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.NoSuchElementException;

@RestControllerAdvice
public class BeneficiaryExceptionHandler {

    @ExceptionHandler(CommandExecutionException.class)
    public ResponseEntity<ApiError> onCommandFailure(CommandExecutionException exception) {
        Throwable cause = exception;
        while (cause.getCause() != null && cause.getCause() != cause) {
            cause = cause.getCause();
        }
        return ResponseEntity.badRequest().body(new ApiError(cleanMessage(cause.getMessage())));
    }

    // le connecteur Axon Server préfixe les messages d'erreur du handler distant
    private String cleanMessage(String message) {
        String prefix = "An exception was thrown by the remote message handling component: ";
        if (message != null && message.startsWith(prefix)) {
            return message.substring(prefix.length());
        }
        return message;
    }

    @ExceptionHandler(InvalidRibException.class)
    public ResponseEntity<ApiError> onInvalidRib(InvalidRibException exception) {
        return ResponseEntity.badRequest().body(new ApiError(exception.getMessage()));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiError> onIllegalArgument(IllegalArgumentException exception) {
        return ResponseEntity.badRequest().body(new ApiError(exception.getMessage()));
    }

    @ExceptionHandler(NoSuchElementException.class)
    public ResponseEntity<ApiError> onNotFound(NoSuchElementException exception) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiError(exception.getMessage()));
    }
}
