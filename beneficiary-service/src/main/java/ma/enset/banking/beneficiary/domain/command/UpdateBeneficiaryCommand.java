package ma.enset.banking.beneficiary.domain.command;

import org.axonframework.modelling.command.TargetAggregateIdentifier;

import ma.enset.banking.common.enums.PersonType;

/**
 * Commande de mise a jour d'un beneficiaire.
 */
public record UpdateBeneficiaryCommand(
        @TargetAggregateIdentifier String id,
        String nom,
        String prenom,
        String rib,
        PersonType typePersonne
) {
}
