package ma.enset.banking.beneficiary.projections;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BeneficiaryRepository extends JpaRepository<BeneficiaryEntity, String> {

    List<BeneficiaryEntity> findAllByOrderByLastNameAscFirstNameAsc();
}
