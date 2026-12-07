package ma.enset.banking.chatbot.dto;

import java.math.BigDecimal;
import java.time.Instant;

public record TransferResponse(
        String id,
        String beneficiaryId,
        String debitRib,
        BigDecimal amount,
        String description,
        String type,
        String state,
        Instant createdAt,
        Instant updatedAt) {
}
