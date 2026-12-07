package ma.enset.banking.common.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Message envoye a l'assistant conversationnel.
 */
public record ChatRequest(
        @NotBlank(message = "Le message est obligatoire")
        @Size(max = 1000, message = "Le message ne peut pas depasser 1000 caracteres")
        String message,

        String conversationId
) {
}
