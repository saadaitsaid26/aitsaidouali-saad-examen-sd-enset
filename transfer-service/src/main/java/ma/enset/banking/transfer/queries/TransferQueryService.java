package ma.enset.banking.transfer.queries;

import ma.enset.banking.transfer.dto.TransferResponse;
import ma.enset.banking.transfer.projections.TransferEntity;
import ma.enset.banking.transfer.projections.TransferRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.NoSuchElementException;

@Service
public class TransferQueryService {

    private final TransferRepository repository;

    public TransferQueryService(TransferRepository repository) {
        this.repository = repository;
    }

    public List<TransferResponse> findAll() {
        return repository.findAllByOrderByCreatedAtDesc()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public TransferResponse findById(String id) {
        return repository.findById(id)
                .map(this::toResponse)
                .orElseThrow(() -> new NoSuchElementException("Virement introuvable : " + id));
    }

    private TransferResponse toResponse(TransferEntity entity) {
        return new TransferResponse(
                entity.getId(),
                entity.getBeneficiaryId(),
                entity.getDebitRib(),
                entity.getAmount(),
                entity.getDescription(),
                entity.getType(),
                entity.getState(),
                entity.getCreatedAt(),
                entity.getUpdatedAt());
    }
}
