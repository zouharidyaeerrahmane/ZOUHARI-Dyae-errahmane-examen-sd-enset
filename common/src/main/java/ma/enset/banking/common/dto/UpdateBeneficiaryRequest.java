package ma.enset.banking.common.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import ma.enset.banking.common.enums.PersonType;

/**
 * Requete de mise a jour d'un beneficiaire.
 */
public record UpdateBeneficiaryRequest(
        @NotBlank(message = "Le nom est obligatoire")
        @Size(min = 2, max = 60, message = "Le nom doit contenir entre 2 et 60 caracteres")
        String nom,

        @NotBlank(message = "Le prenom est obligatoire")
        @Size(min = 2, max = 60, message = "Le prenom doit contenir entre 2 et 60 caracteres")
        String prenom,

        @NotBlank(message = "Le RIB est obligatoire")
        @Pattern(regexp = "\\d{24}", message = "Le RIB doit contenir exactement 24 chiffres")
        String rib,

        @NotNull(message = "Le type de personne est obligatoire")
        PersonType typePersonne
) {
}
