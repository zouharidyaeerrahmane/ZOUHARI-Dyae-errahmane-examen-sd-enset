package ma.enset.banking.common.dto;

/**
 * Reponse d'un endpoint de commande : identifiant de l'agregat et message.
 */
public record CommandResult(
        String id,
        String message
) {
}
