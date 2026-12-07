package ma.enset.banking.transfer.domain.command;

import org.axonframework.modelling.command.TargetAggregateIdentifier;

/**
 * Commande d'annulation d'un virement (PENDING -&gt; CANCELED).
 */
public record CancelTransferCommand(
        @TargetAggregateIdentifier String id
) {
}
