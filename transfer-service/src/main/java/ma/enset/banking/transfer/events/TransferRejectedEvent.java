package ma.enset.banking.transfer.events;

import java.time.Instant;

public record TransferRejectedEvent(String id, String reason, Instant rejectedAt) {
}
