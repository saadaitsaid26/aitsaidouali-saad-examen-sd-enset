package ma.enset.banking.beneficiary.dto;

import java.time.Instant;

public record BeneficiaryResponse(
        String id,
        String firstName,
        String lastName,
        String rib,
        String type,
        Instant createdAt) {
}
