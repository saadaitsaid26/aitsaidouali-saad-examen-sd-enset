package ma.enset.banking.beneficiary.projections;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;

@Entity
@Table(name = "beneficiaries")
public class BeneficiaryEntity {

    @Id
    private String id;
    private String firstName;
    private String lastName;
    private String rib;
    private String type;
    private Instant createdAt;

    protected BeneficiaryEntity() {
    }

    public BeneficiaryEntity(String id, String firstName, String lastName,
                             String rib, String type, Instant createdAt) {
        this.id = id;
        this.firstName = firstName;
        this.lastName = lastName;
        this.rib = rib;
        this.type = type;
        this.createdAt = createdAt;
    }

    public String getId() {
        return id;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public String getRib() {
        return rib;
    }

    public String getType() {
        return type;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
