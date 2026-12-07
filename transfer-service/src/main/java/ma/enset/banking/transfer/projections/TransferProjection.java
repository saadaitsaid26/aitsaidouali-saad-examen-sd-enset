package ma.enset.banking.transfer.projections;

import ma.enset.banking.transfer.aggregates.TransferState;
import ma.enset.banking.transfer.events.TransferCanceledEvent;
import ma.enset.banking.transfer.events.TransferCreatedEvent;
import ma.enset.banking.transfer.events.TransferExecutedEvent;
import ma.enset.banking.transfer.events.TransferRejectedEvent;
import org.axonframework.eventhandling.EventHandler;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class TransferProjection {

    private final TransferRepository repository;

    public TransferProjection(TransferRepository repository) {
        this.repository = repository;
    }

    @EventHandler
    @Transactional
    public void on(TransferCreatedEvent event) {
        repository.save(new TransferEntity(
                event.id(),
                event.beneficiaryId(),
                event.debitRib(),
                event.amount(),
                event.description(),
                event.type(),
                event.createdAt()));
    }

    @EventHandler
    @Transactional
    public void on(TransferExecutedEvent event) {
        updateState(event.id(), TransferState.EXECUTED, event.executedAt());
    }

    @EventHandler
    @Transactional
    public void on(TransferRejectedEvent event) {
        updateState(event.id(), TransferState.REJECTED, event.rejectedAt());
    }

    @EventHandler
    @Transactional
    public void on(TransferCanceledEvent event) {
        updateState(event.id(), TransferState.CANCELED, event.canceledAt());
    }

    private void updateState(String id, TransferState state, java.time.Instant updatedAt) {
        repository.findById(id).ifPresent(entity -> entity.changeState(state, updatedAt));
    }
}
