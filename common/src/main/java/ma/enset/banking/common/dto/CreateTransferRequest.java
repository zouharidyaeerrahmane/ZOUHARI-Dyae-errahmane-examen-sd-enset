package ma.enset.banking.common.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import ma.enset.banking.common.enums.TransferType;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Requete de creation d'un virement.
 * Les regles metier (montant &gt; 100 DH, solde suffisant, RIB valide) sont verifiees cote domaine.
 */
public record CreateTransferRequest(
        @NotBlank(message = "L'identifiant du beneficiaire est obligatoire")
        String beneficiaryId,

        @NotBlank(message = "Le RIB du compte debite est obligatoire")
        @Pattern(regexp = "\\d{24}", message = "Le RIB du compte debite doit contenir 24 chiffres")
        String sourceRib,

        @NotNull(message = "Le montant est obligatoire")
        @DecimalMin(value = "0.0", inclusive = false, message = "Le montant doit etre strictement positif")
        @Digits(integer = 12, fraction = 2, message = "Montant invalide (2 decimales maximum)")
        BigDecimal montant,

        @Size(max = 255, message = "La description ne peut pas depasser 255 caracteres")
        String description,

        @NotNull(message = "La date est obligatoire")
        LocalDate date,

        @NotNull(message = "Le type de virement est obligatoire")
        TransferType type
) {
}
