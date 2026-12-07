package ma.enset.banking.transfer.domain.event;

/**
 * Evenement d'execution d'un virement.
 */
public record TransferExecutedEvent(
        String id
) {
}
