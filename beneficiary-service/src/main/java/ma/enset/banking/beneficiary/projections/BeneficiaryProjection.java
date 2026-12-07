package ma.enset.banking.beneficiary.projections;

import ma.enset.banking.beneficiary.events.BeneficiaryCreatedEvent;
import org.axonframework.eventhandling.EventHandler;
import org.springframework.stereotype.Component;

@Component
public class BeneficiaryProjection {

    private final BeneficiaryRepository repository;

    public BeneficiaryProjection(BeneficiaryRepository repository) {
        this.repository = repository;
    }

    @EventHandler
    public void on(BeneficiaryCreatedEvent event) {
        repository.save(new BeneficiaryEntity(
                event.id(),
                event.firstName(),
                event.lastName(),
                event.rib(),
                event.type(),
                event.createdAt()));
    }
}
