package ma.enset.banking.beneficiary.domain.command;

import org.axonframework.modelling.command.TargetAggregateIdentifier;

/**
 * Commande de suppression d'un beneficiaire.
 */
public record DeleteBeneficiaryCommand(
        @TargetAggregateIdentifier String id
) {
}
