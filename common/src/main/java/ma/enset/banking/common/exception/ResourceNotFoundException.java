package ma.enset.banking.common.exception;

/**
 * Ressource inexistante dans la partie lecture (projection).
 */
public class ResourceNotFoundException extends BusinessException {
    public ResourceNotFoundException(String message) {
        super(message);
    }

    public static ResourceNotFoundException of(String resource, String id) {
        return new ResourceNotFoundException(resource + " introuvable pour l'identifiant " + id);
    }
}
