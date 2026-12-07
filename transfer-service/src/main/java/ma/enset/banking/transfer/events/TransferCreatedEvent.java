package ma.enset.banking.transfer.events;

import ma.enset.banking.transfer.aggregates.TransferType;

import java.math.BigDecimal;
import java.time.Instant;

public record TransferCreatedEvent(
        String id,
        String beneficiaryId,
        String debitRib,
        BigDecimal amount,
        String description,
        TransferType type,
        Instant createdAt) {
}
