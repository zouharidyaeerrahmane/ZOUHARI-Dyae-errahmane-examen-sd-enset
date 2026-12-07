package ma.enset.banking.transfer.domain.command;

import org.axonframework.modelling.command.TargetAggregateIdentifier;

/**
 * Commande d'execution d'un virement (PENDING -&gt; EXECUTED).
 */
public record ExecuteTransferCommand(
        @TargetAggregateIdentifier String id
) {
}
