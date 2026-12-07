package ma.enset.banking.beneficiary.aggregates;

import ma.enset.banking.beneficiary.commands.CreateBeneficiaryCommand;
import ma.enset.banking.beneficiary.events.BeneficiaryCreatedEvent;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.spring.stereotype.Aggregate;

import java.math.BigInteger;
import java.time.Instant;

import static org.axonframework.modelling.command.AggregateLifecycle.apply;

@Aggregate
public class BeneficiaryAggregate {

    @AggregateIdentifier
    private String id;
    private String firstName;
    private String lastName;
    private String rib;
    private String type;

    protected BeneficiaryAggregate() {
    }

    @CommandHandler
    public BeneficiaryAggregate(CreateBeneficiaryCommand command) {
        validate(command);
        apply(new BeneficiaryCreatedEvent(
                command.id(),
                command.firstName().trim(),
                command.lastName().trim(),
                command.rib(),
                command.type(),
                Instant.now()));
    }

    @EventSourcingHandler
    public void on(BeneficiaryCreatedEvent event) {
        this.id = event.id();
        this.firstName = event.firstName();
        this.lastName = event.lastName();
        this.rib = event.rib();
        this.type = event.type();
    }

    private void validate(CreateBeneficiaryCommand command) {
        requireText(command.firstName(), "Le prénom est obligatoire");
        requireText(command.lastName(), "Le nom est obligatoire");
        requireText(command.rib(), "Le RIB est obligatoire");
        if (!"PHYSIQUE".equals(command.type()) && !"MORALE".equals(command.type())) {
            throw new IllegalArgumentException("Type invalide : attendu PHYSIQUE ou MORALE");
        }
        if (!simulateRibValidation(command.rib())) {
            throw new InvalidRibException("RIB invalide : " + command.rib());
        }
    }

    // simulation POC : réponse du service REST de validation du RIB
    private boolean simulateRibValidation(String rib) {
        if (!rib.matches("\\d{24}")) {
            return false;
        }
        BigInteger body = new BigInteger(rib.substring(0, 22));
        int key = 97 - body.mod(BigInteger.valueOf(97)).intValue();
        return key == Integer.parseInt(rib.substring(22));
    }

    private void requireText(String value, String message) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(message);
        }
    }
}
