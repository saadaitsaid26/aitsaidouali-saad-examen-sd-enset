package ma.enset.banking.transfer.aggregates;

import ma.enset.banking.transfer.client.BeneficiaryClient;
import ma.enset.banking.transfer.commands.CancelTransferCommand;
import ma.enset.banking.transfer.commands.CreateTransferCommand;
import ma.enset.banking.transfer.commands.ExecuteTransferCommand;
import ma.enset.banking.transfer.commands.RejectTransferCommand;
import ma.enset.banking.transfer.events.TransferCanceledEvent;
import ma.enset.banking.transfer.events.TransferCreatedEvent;
import ma.enset.banking.transfer.events.TransferExecutedEvent;
import ma.enset.banking.transfer.events.TransferRejectedEvent;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.spring.stereotype.Aggregate;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;
import java.time.Instant;

import static org.axonframework.modelling.command.AggregateLifecycle.apply;

@Aggregate
public class TransferAggregate {

    private static final BigDecimal MINIMUM_AMOUNT = new BigDecimal("100");

    @AggregateIdentifier
    private String id;
    private String beneficiaryId;
    private String debitRib;
    private BigDecimal amount;
    private String description;
    private TransferType type;
    private TransferState state;
    private Instant createdAt;

    protected TransferAggregate() {
    }

    @CommandHandler
    public TransferAggregate(CreateTransferCommand command,
                             @Autowired BeneficiaryClient beneficiaryClient) {
        validate(command, beneficiaryClient);
        apply(new TransferCreatedEvent(
                command.id(),
                command.beneficiaryId(),
                command.debitRib(),
                command.amount(),
                command.description(),
                command.type(),
                Instant.now()));
    }

    @CommandHandler
    public void handle(ExecuteTransferCommand command) {
        requirePending();
        apply(new TransferExecutedEvent(command.id(), Instant.now()));
    }

    @CommandHandler
    public void handle(RejectTransferCommand command) {
        requirePending();
        apply(new TransferRejectedEvent(command.id(), command.reason(), Instant.now()));
    }

    @CommandHandler
    public void handle(CancelTransferCommand command) {
        requirePending();
        apply(new TransferCanceledEvent(command.id(), Instant.now()));
    }

    @EventSourcingHandler
    public void on(TransferCreatedEvent event) {
        this.id = event.id();
        this.beneficiaryId = event.beneficiaryId();
        this.debitRib = event.debitRib();
        this.amount = event.amount();
        this.description = event.description();
        this.type = event.type();
        this.createdAt = event.createdAt();
        this.state = TransferState.PENDING;
    }

    @EventSourcingHandler
    public void on(TransferExecutedEvent event) {
        this.state = TransferState.EXECUTED;
    }

    @EventSourcingHandler
    public void on(TransferRejectedEvent event) {
        this.state = TransferState.REJECTED;
    }

    @EventSourcingHandler
    public void on(TransferCanceledEvent event) {
        this.state = TransferState.CANCELED;
    }

    private void validate(CreateTransferCommand command, BeneficiaryClient beneficiaryClient) {
        requireText(command.beneficiaryId(), "Le bénéficiaire est obligatoire");
        requireText(command.debitRib(), "Le RIB débité est obligatoire");
        if (command.type() == null) {
            throw new InvalidTransferException("Le type est obligatoire : NORMAL ou INSTANTANE");
        }
        if (command.amount() == null || command.amount().compareTo(MINIMUM_AMOUNT) <= 0) {
            throw new InvalidTransferException("Le montant doit être strictement supérieur à 100 DH");
        }
        if (!beneficiaryClient.exists(command.beneficiaryId())) {
            throw new UnknownBeneficiaryException("Bénéficiaire inexistant : " + command.beneficiaryId());
        }
        if (!simulateBalanceCheck(command.debitRib(), command.amount())) {
            throw new InsufficientBalanceException("Solde insuffisant pour le montant " + command.amount());
        }
    }

    private void requirePending() {
        if (state != TransferState.PENDING) {
            throw new InvalidTransitionException(
                    "Transition interdite depuis l'état " + state + " ; seul PENDING est autorisé");
        }
    }

    // simulation POC : contrôle du solde par le système bancaire (solde fixe de 5 000 DH)
    private boolean simulateBalanceCheck(String debitRib, BigDecimal amount) {
        BigDecimal simulatedBalance = new BigDecimal("5000");
        return simulatedBalance.compareTo(amount) >= 0;
    }

    private void requireText(String value, String message) {
        if (value == null || value.isBlank()) {
            throw new InvalidTransferException(message);
        }
    }
}
