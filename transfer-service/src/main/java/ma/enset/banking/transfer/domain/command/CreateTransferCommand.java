package ma.enset.banking.transfer.domain.command;

import ma.enset.banking.common.enums.TransferType;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Commande de creation d'un virement (write side).
 */
public record CreateTransferCommand(
        String id,
        String beneficiaryId,
        String sourceRib,
        BigDecimal montant,
        String description,
        LocalDate date,
        TransferType type
) {
}
