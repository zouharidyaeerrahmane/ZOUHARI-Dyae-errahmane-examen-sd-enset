package ma.enset.banking.common.exception;

/**
 * Exception racine des violations de regles metier.
 */
public class BusinessException extends RuntimeException {
    public BusinessException(String message) {
        super(message);
    }

    public BusinessException(String message, Throwable cause) {
        super(message, cause);
    }
}
