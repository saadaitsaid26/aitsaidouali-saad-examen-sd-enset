package ma.enset.banking.beneficiary.events;

import java.time.Instant;

public record BeneficiaryCreatedEvent(
        String id,
        String firstName,
        String lastName,
        String rib,
        String type,
        Instant createdAt) {
}
