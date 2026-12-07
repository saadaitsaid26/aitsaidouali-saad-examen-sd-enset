package ma.enset.banking.beneficiary.controllers;

import ma.enset.banking.beneficiary.dto.BeneficiaryResponse;
import ma.enset.banking.beneficiary.queries.BeneficiaryQueryService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/queries/beneficiaries")
public class BeneficiaryQueryController {

    private final BeneficiaryQueryService queryService;

    public BeneficiaryQueryController(BeneficiaryQueryService queryService) {
        this.queryService = queryService;
    }

    @GetMapping
    public List<BeneficiaryResponse> findAll() {
        return queryService.findAll();
    }

    @GetMapping("/{id}")
    public BeneficiaryResponse findById(@PathVariable String id) {
        return queryService.findById(id);
    }
}
