package ma.enset.banking.beneficiary.queries;

import ma.enset.banking.beneficiary.dto.BeneficiaryResponse;
import ma.enset.banking.beneficiary.projections.BeneficiaryEntity;
import ma.enset.banking.beneficiary.projections.BeneficiaryRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.NoSuchElementException;

@Service
public class BeneficiaryQueryService {

    private final BeneficiaryRepository repository;

    public BeneficiaryQueryService(BeneficiaryRepository repository) {
        this.repository = repository;
    }

    public List<BeneficiaryResponse> findAll() {
        return repository.findAllByOrderByLastNameAscFirstNameAsc()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public BeneficiaryResponse findById(String id) {
        return repository.findById(id)
                .map(this::toResponse)
                .orElseThrow(() -> new NoSuchElementException("Bénéficiaire introuvable : " + id));
    }

    private BeneficiaryResponse toResponse(BeneficiaryEntity entity) {
        return new BeneficiaryResponse(
                entity.getId(),
                entity.getFirstName(),
                entity.getLastName(),
                entity.getRib(),
                entity.getType(),
                entity.getCreatedAt());
    }
}
