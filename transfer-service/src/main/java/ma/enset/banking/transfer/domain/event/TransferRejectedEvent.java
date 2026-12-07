package ma.enset.banking.transfer.domain.event;

/**
 * Evenement de rejet d'un virement (motif obligatoire).
 */
public record TransferRejectedEvent(
        String id,
        String motif
) {
}
