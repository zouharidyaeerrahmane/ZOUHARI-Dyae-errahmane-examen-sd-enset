package ma.enset.banking.transfer.domain.command;

import org.axonframework.modelling.command.TargetAggregateIdentifier;

/**
 * Commande de rejet d'un virement (PENDING -&gt; REJECTED).
 */
public record RejectTransferCommand(
        @TargetAggregateIdentifier String id,
        String motif
) {
}
