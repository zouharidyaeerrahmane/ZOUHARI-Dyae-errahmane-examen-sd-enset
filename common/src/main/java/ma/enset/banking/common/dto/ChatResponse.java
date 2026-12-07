package ma.enset.banking.common.dto;

import java.time.Instant;
import java.util.List;

/**
 * Reponse de l'assistant conversationnel : texte, outils MCP invoques et sources.
 */
public record ChatResponse(
        String conversationId,
        String answer,
        List<String> toolsUsed,
        Instant timestamp
) {
    public ChatResponse(String conversationId, String answer, List<String> toolsUsed) {
        this(conversationId, answer, toolsUsed, Instant.now());
    }
}
