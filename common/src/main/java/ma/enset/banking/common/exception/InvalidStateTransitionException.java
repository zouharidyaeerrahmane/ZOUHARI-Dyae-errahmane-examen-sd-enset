package ma.enset.banking.common.exception;

/**
 * Transition d'etat d'un virement non autorisee.
 */
public class InvalidStateTransitionException extends BusinessException {
    public InvalidStateTransitionException(String message) {
        super(message);
    }
}
