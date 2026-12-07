package ma.enset.banking.beneficiary.domain.command;

import ma.enset.banking.common.enums.PersonType;

/**
 * Commande de creation d'un beneficiaire (cote write / CQRS).
 */
public record CreateBeneficiaryCommand(
        String id,
        String nom,
        String prenom,
        String rib,
        PersonType typePersonne
) {
}
