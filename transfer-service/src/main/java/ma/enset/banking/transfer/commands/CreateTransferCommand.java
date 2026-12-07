package ma.enset.banking.transfer.commands;

import ma.enset.banking.transfer.aggregates.TransferType;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

import java.math.BigDecimal;

public record CreateTransferCommand(
        @TargetAggregateIdentifier String id,
        String beneficiaryId,
        String debitRib,
        BigDecimal amount,
        String description,
        TransferType type) {
}
