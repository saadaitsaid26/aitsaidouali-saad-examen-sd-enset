package ma.enset.banking.transfer.events;

import java.time.Instant;

public record TransferExecutedEvent(String id, Instant executedAt) {
}
