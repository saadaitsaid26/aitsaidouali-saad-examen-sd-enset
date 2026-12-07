package ma.enset.banking.beneficiary.dto;

public record CreateBeneficiaryRequest(
        String firstName,
        String lastName,
        String rib,
        String type) {
}
