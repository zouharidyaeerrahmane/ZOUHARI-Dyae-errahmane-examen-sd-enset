package ma.enset.banking.common.dto;

import ma.enset.banking.common.enums.TransferStatus;
import ma.enset.banking.common.enums.TransferType;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

/**
 * Vue de lecture d'un virement (cote query).
 */
public record TransferDto(
        String id,
        String beneficiaryId,
        String sourceRib,
        BigDecimal montant,
        String description,
        LocalDate date,
        TransferType type,
        TransferStatus status,
        Instant createdAt,
        Instant updatedAt,
        String motifRejet
) {
}
