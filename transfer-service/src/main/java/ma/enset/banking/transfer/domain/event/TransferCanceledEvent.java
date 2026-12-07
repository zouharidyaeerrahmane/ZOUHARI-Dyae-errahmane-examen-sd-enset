package ma.enset.banking.transfer.domain.event;

/**
 * Evenement d'annulation d'un virement.
 */
public record TransferCanceledEvent(
        String id
) {
}
