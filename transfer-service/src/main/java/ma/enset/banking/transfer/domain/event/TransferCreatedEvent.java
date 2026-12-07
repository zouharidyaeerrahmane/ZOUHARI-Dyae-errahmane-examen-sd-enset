package ma.enset.banking.transfer.domain.event;

import ma.enset.banking.common.enums.TransferType;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Evenement de creation d'un virement ; l'etat initial est PENDING.
 */
public record TransferCreatedEvent(
        String id,
        String beneficiaryId,
        String sourceRib,
        BigDecimal montant,
        String description,
        LocalDate date,
        TransferType type
) {
}
