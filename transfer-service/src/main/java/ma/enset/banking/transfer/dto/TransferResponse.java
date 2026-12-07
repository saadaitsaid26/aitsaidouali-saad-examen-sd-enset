package ma.enset.banking.transfer.dto;

import ma.enset.banking.transfer.aggregates.TransferState;
import ma.enset.banking.transfer.aggregates.TransferType;

import java.math.BigDecimal;
import java.time.Instant;

public record TransferResponse(
        String id,
        String beneficiaryId,
        String debitRib,
        BigDecimal amount,
        String description,
        TransferType type,
        TransferState state,
        Instant createdAt,
        Instant updatedAt) {
}
