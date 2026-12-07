package ma.enset.banking.beneficiary.domain.event;

/**
 * Evenement de suppression d'un beneficiaire.
 */
public record BeneficiaryDeletedEvent(
        String id
) {
}
