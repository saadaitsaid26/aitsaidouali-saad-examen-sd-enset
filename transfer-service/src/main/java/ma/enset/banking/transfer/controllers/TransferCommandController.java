package ma.enset.banking.transfer.controllers;

import ma.enset.banking.transfer.aggregates.TransferState;
import ma.enset.banking.transfer.commands.CancelTransferCommand;
import ma.enset.banking.transfer.commands.CreateTransferCommand;
import ma.enset.banking.transfer.commands.ExecuteTransferCommand;
import ma.enset.banking.transfer.commands.RejectTransferCommand;
import ma.enset.banking.transfer.dto.CreateTransferRequest;
import ma.enset.banking.transfer.dto.RejectTransferRequest;
import ma.enset.banking.transfer.dto.TransferCreatedResponse;
import ma.enset.banking.transfer.dto.TransferStatusResponse;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/commands/transfers")
public class TransferCommandController {

    private final CommandGateway commandGateway;

    public TransferCommandController(CommandGateway commandGateway) {
        this.commandGateway = commandGateway;
    }

    @PostMapping
    public ResponseEntity<TransferCreatedResponse> create(@RequestBody CreateTransferRequest request) {
        String id = UUID.randomUUID().toString();
        commandGateway.sendAndWait(new CreateTransferCommand(
                id,
                request.beneficiaryId(),
                request.debitRib(),
                request.amount(),
                request.description(),
                request.type()));
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new TransferCreatedResponse(id, TransferState.PENDING, "Virement créé"));
    }

    @PostMapping("/{id}/execute")
    public TransferStatusResponse execute(@PathVariable String id) {
        commandGateway.sendAndWait(new ExecuteTransferCommand(id));
        return new TransferStatusResponse(id, TransferState.EXECUTED);
    }

    @PostMapping("/{id}/reject")
    public TransferStatusResponse reject(@PathVariable String id,
                                         @RequestBody(required = false) RejectTransferRequest request) {
        String reason = request != null && request.reason() != null
                ? request.reason()
                : "Rejet manuel";
        commandGateway.sendAndWait(new RejectTransferCommand(id, reason));
        return new TransferStatusResponse(id, TransferState.REJECTED);
    }

    @PostMapping("/{id}/cancel")
    public TransferStatusResponse cancel(@PathVariable String id) {
        commandGateway.sendAndWait(new CancelTransferCommand(id));
        return new TransferStatusResponse(id, TransferState.CANCELED);
    }
}
