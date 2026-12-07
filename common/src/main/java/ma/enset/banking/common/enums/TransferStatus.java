package ma.enset.banking.common.enums;

/**
 * Etats d'un virement et transitions autorisees.
 *
 * <pre>
 *   PENDING --> EXECUTED
 *      |  \--> REJECTED
 *      \-----> CANCELED
 *   EXECUTED / REJECTED / CANCELED sont des etats terminaux.
 * </pre>
 */
public enum TransferStatus {
    PENDING,
    EXECUTED,
    REJECTED,
    CANCELED;

    public boolean isTerminal() {
        return this != PENDING;
    }

    public boolean canTransitionTo(TransferStatus target) {
        return this == PENDING && target != null && target != PENDING;
    }
}
