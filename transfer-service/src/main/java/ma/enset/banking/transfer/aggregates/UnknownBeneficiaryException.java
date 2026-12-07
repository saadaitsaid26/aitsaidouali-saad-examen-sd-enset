package ma.enset.banking.transfer.aggregates;

public class UnknownBeneficiaryException extends RuntimeException {

    public UnknownBeneficiaryException(String message) {
        super(message);
    }
}
