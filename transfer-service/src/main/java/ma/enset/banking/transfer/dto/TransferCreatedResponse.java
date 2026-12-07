package ma.enset.banking.transfer.dto;

import ma.enset.banking.transfer.aggregates.TransferState;

public record TransferCreatedResponse(String id, TransferState state, String message) {
}
