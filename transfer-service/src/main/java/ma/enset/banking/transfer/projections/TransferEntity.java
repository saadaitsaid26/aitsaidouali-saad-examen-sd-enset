package ma.enset.banking.transfer.projections;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import ma.enset.banking.transfer.aggregates.TransferState;
import ma.enset.banking.transfer.aggregates.TransferType;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "transfers")
public class TransferEntity {

    @Id
    private String id;
    private String beneficiaryId;
    private String debitRib;
    private BigDecimal amount;
    private String description;
    @Enumerated(EnumType.STRING)
    private TransferType type;
    @Enumerated(EnumType.STRING)
    private TransferState state;
    private Instant createdAt;
    private Instant updatedAt;

    protected TransferEntity() {
    }

    public TransferEntity(String id, String beneficiaryId, String debitRib, BigDecimal amount,
                          String description, TransferType type, Instant createdAt) {
        this.id = id;
        this.beneficiaryId = beneficiaryId;
        this.debitRib = debitRib;
        this.amount = amount;
        this.description = description;
        this.type = type;
        this.state = TransferState.PENDING;
        this.createdAt = createdAt;
        this.updatedAt = createdAt;
    }

    public void changeState(TransferState newState, Instant updatedAt) {
        this.state = newState;
        this.updatedAt = updatedAt;
    }

    public String getId() {
        return id;
    }

    public String getBeneficiaryId() {
        return beneficiaryId;
    }

    public String getDebitRib() {
        return debitRib;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public String getDescription() {
        return description;
    }

    public TransferType getType() {
        return type;
    }

    public TransferState getState() {
        return state;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}
