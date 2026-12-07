package ma.enset.banking.transfer.commands;

import org.axonframework.modelling.command.TargetAggregateIdentifier;

public record ExecuteTransferCommand(@TargetAggregateIdentifier String id) {
}
