package ma.enset.banking.transfer.aggregates;

public enum TransferState {
    PENDING,
    EXECUTED,
    REJECTED,
    CANCELED
}
