package ma.enset.banking.transfer.events;

import java.time.Instant;

public record TransferCanceledEvent(String id, Instant canceledAt) {
}
