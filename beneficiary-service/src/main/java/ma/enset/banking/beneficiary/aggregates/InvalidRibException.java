package ma.enset.banking.beneficiary.aggregates;

public class InvalidRibException extends RuntimeException {

    public InvalidRibException(String message) {
        super(message);
    }
}
