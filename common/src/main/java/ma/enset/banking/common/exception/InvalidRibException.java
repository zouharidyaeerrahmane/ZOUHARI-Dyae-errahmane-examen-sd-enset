package ma.enset.banking.common.exception;

/**
 * RIB invalide : format incorrect, cle RIB erronee ou refus du service de validation.
 */
public class InvalidRibException extends BusinessException {
    public InvalidRibException(String message) {
        super(message);
    }
}
