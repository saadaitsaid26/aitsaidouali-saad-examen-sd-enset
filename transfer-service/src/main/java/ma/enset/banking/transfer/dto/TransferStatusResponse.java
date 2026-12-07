package ma.enset.banking.transfer.dto;

import ma.enset.banking.transfer.aggregates.TransferState;

public record TransferStatusResponse(String id, TransferState state) {
}
