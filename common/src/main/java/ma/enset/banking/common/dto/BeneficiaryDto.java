package ma.enset.banking.common.dto;

import ma.enset.banking.common.enums.PersonType;

import java.time.Instant;

/**
 * Vue de lecture d'un beneficiaire (cote query).
 */
public record BeneficiaryDto(
        String id,
        String nom,
        String prenom,
        String rib,
        PersonType typePersonne,
        Instant createdAt,
        Instant updatedAt
) {
    public String fullName() {
        return prenom + " " + nom;
    }
}
