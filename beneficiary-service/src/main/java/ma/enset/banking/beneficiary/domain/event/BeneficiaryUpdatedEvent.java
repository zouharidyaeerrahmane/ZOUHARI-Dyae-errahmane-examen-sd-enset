package ma.enset.banking.beneficiary.domain.event;

import ma.enset.banking.common.enums.PersonType;

/**
 * Evenement de mise a jour d'un beneficiaire.
 */
public record BeneficiaryUpdatedEvent(
        String id,
        String nom,
        String prenom,
        String rib,
        PersonType typePersonne
) {
}
