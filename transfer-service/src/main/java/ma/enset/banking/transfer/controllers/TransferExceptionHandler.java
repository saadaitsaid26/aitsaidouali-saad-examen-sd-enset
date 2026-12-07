package ma.enset.banking.transfer.controllers;

import ma.enset.banking.transfer.aggregates.InsufficientBalanceException;
import ma.enset.banking.transfer.aggregates.InvalidTransferException;
import ma.enset.banking.transfer.aggregates.InvalidTransitionException;
import ma.enset.banking.transfer.aggregates.UnknownBeneficiaryException;
import ma.enset.banking.transfer.dto.ApiError;
import org.axonframework.commandhandling.CommandExecutionException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.client.ResourceAccessException;

import java.util.NoSuchElementException;

@RestControllerAdvice
public class TransferExceptionHandler {

    @ExceptionHandler(CommandExecutionException.class)
    public ResponseEntity<ApiError> onCommandFailure(CommandExecutionException exception) {
        Throwable cause = exception;
        while (cause.getCause() != null && cause.getCause() != cause) {
            cause = cause.getCause();
        }
        HttpStatus status = cause instanceof InvalidTransitionException
                || isTransitionMessage(cause.getMessage())
                ? HttpStatus.CONFLICT
                : HttpStatus.BAD_REQUEST;
        return ResponseEntity.status(status).body(new ApiError(cleanMessage(cause.getMessage())));
    }

    private boolean isTransitionMessage(String message) {
        String cleaned = cleanMessage(message);
        return cleaned != null && cleaned.startsWith("Transition interdite");
    }

    @ExceptionHandler({InvalidTransferException.class, InsufficientBalanceException.class,
            UnknownBeneficiaryException.class})
    public ResponseEntity<ApiError> onBusinessFailure(RuntimeException exception) {
        return ResponseEntity.badRequest().body(new ApiError(exception.getMessage()));
    }

    @ExceptionHandler(InvalidTransitionException.class)
    public ResponseEntity<ApiError> onInvalidTransition(InvalidTransitionException exception) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(new ApiError(exception.getMessage()));
    }

    @ExceptionHandler(ResourceAccessException.class)
    public ResponseEntity<ApiError> onBeneficiaryUnavailable(ResourceAccessException exception) {
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(new ApiError("Service bénéficiaire indisponible"));
    }

    @ExceptionHandler(NoSuchElementException.class)
    public ResponseEntity<ApiError> onNotFound(NoSuchElementException exception) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiError(exception.getMessage()));
    }

    // le connecteur Axon Server préfixe les messages d'erreur du handler distant
    private String cleanMessage(String message) {
        String prefix = "An exception was thrown by the remote message handling component: ";
        if (message != null && message.startsWith(prefix)) {
            return message.substring(prefix.length());
        }
        return message;
    }
}
