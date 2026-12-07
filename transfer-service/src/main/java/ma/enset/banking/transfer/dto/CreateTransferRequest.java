package ma.enset.banking.transfer.dto;

import ma.enset.banking.transfer.aggregates.TransferType;

import java.math.BigDecimal;

public record CreateTransferRequest(
        String beneficiaryId,
        String debitRib,
        BigDecimal amount,
        String description,
        TransferType type) {
}
