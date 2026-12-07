package ma.enset.banking.beneficiary.domain.event;

import ma.enset.banking.common.enums.PersonType;

/**
 * Evenement de creation d'un beneficiaire (stocke dans l'Event Store).
 * L'horodatage est porte par le message Axon (et non par le payload), ce qui rend
 * les evenements deterministes et facilite les tests.
 */
public record BeneficiaryCreatedEvent(
        String id,
        String nom,
        String prenom,
        String rib,
        PersonType typePersonne
) {
}
