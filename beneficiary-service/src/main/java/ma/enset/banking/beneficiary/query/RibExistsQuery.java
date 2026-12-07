package ma.enset.banking.beneficiary.query;

/**
 * Requete CQRS de verification de l'unicite d'un RIB.
 * Le controleur de commande interroge le modele de lecture avant d'envoyer la commande.
 */
public record RibExistsQuery(
        String rib,
        String excludedBeneficiaryId
) {
    public RibExistsQuery(String rib) {
        this(rib, null);
    }
}
