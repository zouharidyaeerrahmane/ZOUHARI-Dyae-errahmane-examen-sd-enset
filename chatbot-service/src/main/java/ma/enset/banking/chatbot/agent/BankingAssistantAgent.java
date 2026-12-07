package ma.enset.banking.chatbot.agent;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.stereotype.Service;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Agent conversationnel bancaire.
 *
 * <p>Pipeline agentique :</p>
 * <ol>
 *   <li>comprehension : normalisation du message et detection d'intention ;</li>
 *   <li>planification : choix des outils MCP (lecture des beneficiaires / virements) ;</li>
 *   <li>action : invocation des outils MCP (JSON-RPC via le transport SSE) ;</li>
 *   <li>synthese : mise en forme de la reponse en francais.</li>
 * </ol>
 *
 * <p>L'implementation est deterministe (sans cle LLM) afin que le POC soit testable
 * hors ligne ; l'architecture permet de remplacer la detection d'intention par un
 * LLM (ChatClient Spring AI) sans modifier les outils MCP.</p>
 */
@Service
public class BankingAssistantAgent {

    private static final Logger log = LoggerFactory.getLogger(BankingAssistantAgent.class);
    private static final Pattern UUID_PATTERN = Pattern.compile(
            "[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}");
    private static final Pattern RIB_PATTERN = Pattern.compile("\\d{24}");

    private final ObjectMapper mapper;
    private final Map<String, ToolCallback> tools = new LinkedHashMap<>();

    public BankingAssistantAgent(ToolCallbackProvider toolCallbackProvider, ObjectMapper mapper) {
        this.mapper = mapper;
        for (ToolCallback callback : toolCallbackProvider.getToolCallbacks()) {
            String name = callback.getToolDefinition().name();
            tools.put(name, callback);
            log.info("Outil MCP disponible : {}", name);
        }
        log.info("Assistant initialise avec {} outils MCP", tools.size());
    }

    public AssistantAnswer answer(String message) {
        String input = normalize(message);
        List<String> used = new ArrayList<>();

        if (input.isBlank() || containsAny(input, "bonjour", "salut", "salam", "hello", "bonsoir")) {
            return new AssistantAnswer(welcome(), used);
        }
        if (containsAny(input, "aide", "help", "que peux-tu", "que sais-tu", "capacites")) {
            return new AssistantAnswer(capabilities(), used);
        }

        // 1) Recherche par RIB (24 chiffres)
        Matcher ribMatcher = RIB_PATTERN.matcher(input);
        if (ribMatcher.find()) {
            String rib = ribMatcher.group();
            String json = invoke("find_beneficiary_by_rib", "{\"rib\":\"" + rib + "\"}", used);
            return new AssistantAnswer(formatBeneficiary(json, "RIB " + rib), used);
        }

        // 2) Identifiant UUID present dans le message
        Matcher uuidMatcher = UUID_PATTERN.matcher(message);
        Optional<String> uuid = uuidMatcher.find() ? Optional.of(uuidMatcher.group()) : Optional.empty();
        if (uuid.isPresent()) {
            String id = uuid.get();
            if (input.contains("beneficiaire")) {
                String json = invoke("get_beneficiary", "{\"id\":\"" + id + "\"}", used);
                return new AssistantAnswer(formatBeneficiary(json, "identifiant " + id), used);
            }
            String json = invoke("get_transfer", "{\"id\":\"" + id + "\"}", used);
            return new AssistantAnswer(formatTransfer(json), used);
        }

        // 3) Statistiques des virements
        if (containsAny(input, "statistique", "combien", "nombre", "resume", "recapitulatif", "bilan")) {
            if (input.contains("beneficiaire")) {
                String json = invoke("count_beneficiaries", "{}", used);
                return new AssistantAnswer("Le nombre total de beneficiaires est de " + json + ".", used);
            }
            if (input.contains("virement")) {
                String json = invoke("transfer_statistics", "{}", used);
                return new AssistantAnswer(formatStatistics(json), used);
            }
        }

        // 4) Beneficiaires
        if (input.contains("beneficiaire")) {
            if (containsAny(input, "liste", "affiche", "tous", "toutes", "montre", "donne")) {
                String json = invoke("list_beneficiaries", "{}", used);
                return new AssistantAnswer(formatBeneficiaryList(json), used);
            }
            String query = extractSearchTerm(message);
            String args = query.isEmpty() ? "{}" : "{\"query\":\"" + escape(query) + "\"}";
            String json = invoke("list_beneficiaries", args, used);
            return new AssistantAnswer(formatBeneficiaryList(json), used);
        }

        // 5) Virements
        if (input.contains("virement") || input.contains("transfert")) {
            String status = detectStatus(input);
            if (status != null) {
                String json = invoke("list_transfers", "{\"status\":\"" + status + "\"}", used);
                return new AssistantAnswer("Virements au statut " + status + " :\n" + formatTransferList(json), used);
            }
            String json = invoke("list_transfers", "{}", used);
            return new AssistantAnswer(formatTransferList(json), used);
        }

        // 6) Repli
        return new AssistantAnswer(capabilities(), used);
    }

    private String invoke(String toolName, String jsonInput, List<String> used) {
        ToolCallback callback = findTool(toolName);
        if (callback == null) {
            log.warn("Outil MCP indisponible : {}", toolName);
            return "{\"error\":\"Outil MCP " + toolName + " indisponible (service metier non joignable).\"}";
        }
        used.add(toolName);
        try {
            log.info("Appel de l'outil MCP {} avec {}", toolName, jsonInput);
            String raw = callback.call(jsonInput);
            log.debug("Reponse brute MCP {} : {}", toolName, raw);
            return unwrapMcpContent(raw);
        } catch (Exception ex) {
            log.error("Echec de l'outil MCP {} : {}", toolName, ex.getMessage());
            return "{\"error\":\"Echec de l'appel MCP : " + escape(ex.getMessage()) + "\"}";
        }
    }

    /**
     * Les outils MCP renvoient une liste de contenus (CallToolResult.content).
     * Spring AI serialise cette liste en JSON : [{"type":"text","text":"..."}].
     * On extrait le texte utile avant de le parser comme donnee metier.
     */
    private String unwrapMcpContent(String raw) {
        JsonNode node = readTree(raw);
        if (node != null && node.isArray() && !node.isEmpty()) {
            JsonNode first = node.get(0);
            if (first.hasNonNull("text")) {
                return first.get("text").asText();
            }
        }
        if (node != null && node.hasNonNull("text")) {
            return node.get("text").asText();
        }
        return raw;
    }

    private ToolCallback findTool(String expectedName) {        ToolCallback direct = tools.get(expectedName);
        if (direct != null) {
            return direct;
        }
        return tools.entrySet().stream()
                .filter(entry -> entry.getKey().endsWith(expectedName))
                .map(Map.Entry::getValue)
                .findFirst()
                .orElse(null);
    }

    private String formatBeneficiaryList(String json) {
        JsonNode node = readTree(json);
        if (node == null) {
            return unavailable(json);
        }
        if (!node.isArray()) {
            return formatBeneficiary(json, "");
        }
        if (node.isEmpty()) {
            return "Aucun beneficiaire ne correspond a votre recherche.";
        }
        StringBuilder sb = new StringBuilder("J'ai trouve ").append(node.size()).append(" beneficiaire(s) :\n");
        int limit = Math.min(node.size(), 10);
        for (int i = 0; i < limit; i++) {
            JsonNode b = node.get(i);
            sb.append("- ").append(b.path("prenom").asText()).append(" ")
                    .append(b.path("nom").asText())
                    .append(" | RIB ").append(b.path("rib").asText())
                    .append(" | ").append(b.path("typePersonne").asText())
                    .append(" | id ").append(b.path("id").asText()).append("\n");
        }
        if (node.size() > limit) {
            sb.append("... et ").append(node.size() - limit).append(" autre(s).");
        }
        return sb.toString().trim();
    }

    private String formatBeneficiary(String json, String context) {
        JsonNode node = readTree(json);
        if (node == null || node.has("error") || node.has("status")) {
            return "Je n'ai pas trouve de beneficiaire " + context + ". " + errorMessage(json);
        }
        return "Beneficiaire " + (context.isEmpty() ? "" : "(" + context + ") ") + ":\n"
                + "- Nom : " + node.path("prenom").asText() + " " + node.path("nom").asText() + "\n"
                + "- RIB : " + node.path("rib").asText() + "\n"
                + "- Type : " + node.path("typePersonne").asText() + "\n"
                + "- Identifiant : " + node.path("id").asText();
    }

    private String formatTransferList(String json) {
        JsonNode node = readTree(json);
        if (node == null) {
            return unavailable(json);
        }
        if (!node.isArray()) {
            return formatTransfer(json);
        }
        if (node.isEmpty()) {
            return "Aucun virement ne correspond a votre demande.";
        }
        StringBuilder sb = new StringBuilder();
        sb.append(node.size()).append(" virement(s) :\n");
        int limit = Math.min(node.size(), 10);
        for (int i = 0; i < limit; i++) {
            JsonNode t = node.get(i);
            sb.append("- ").append(t.path("montant").asText()).append(" DH")
                    .append(" | ").append(t.path("status").asText())
                    .append(" | ").append(t.path("type").asText())
                    .append(" | beneficiaire ").append(t.path("beneficiaryId").asText())
                    .append(" | id ").append(t.path("id").asText()).append("\n");
        }
        if (node.size() > limit) {
            sb.append("... et ").append(node.size() - limit).append(" autre(s).");
        }
        return sb.toString().trim();
    }

    private String formatTransfer(String json) {
        JsonNode node = readTree(json);
        if (node == null || node.has("error") || node.has("message")) {
            return "Je n'ai pas trouve ce virement. " + errorMessage(json);
        }
        return "Virement :\n"
                + "- Identifiant : " + node.path("id").asText() + "\n"
                + "- Montant : " + node.path("montant").asText() + " DH\n"
                + "- Etat : " + node.path("status").asText() + "\n"
                + "- Type : " + node.path("type").asText() + "\n"
                + "- Beneficiaire : " + node.path("beneficiaryId").asText() + "\n"
                + "- Compte debite : " + node.path("sourceRib").asText() + "\n"
                + "- Date : " + node.path("date").asText()
                + (node.hasNonNull("motifRejet")
                    ? "\n- Motif de rejet : " + node.path("motifRejet").asText() : "");
    }

    private String formatStatistics(String json) {
        JsonNode node = readTree(json);
        if (node == null || !node.isObject()) {
            return unavailable(json);
        }
        return "Statistiques des virements :\n"
                + "- En attente (PENDING) : " + node.path("PENDING").asLong() + "\n"
                + "- Executes (EXECUTED) : " + node.path("EXECUTED").asLong() + "\n"
                + "- Rejetes (REJECTED) : " + node.path("REJECTED").asLong() + "\n"
                + "- Annules (CANCELED) : " + node.path("CANCELED").asLong() + "\n"
                + "- Total : " + node.path("TOTAL").asLong();
    }

    private JsonNode readTree(String json) {
        try {
            return mapper.readTree(json);
        } catch (Exception ex) {
            return null;
        }
    }

    private String unavailable(String raw) {
        return "Je n'ai pas pu recuperer les donnees aupres du service metier : " + errorMessage(raw);
    }

    private String errorMessage(String json) {
        JsonNode node = readTree(json);
        if (node != null && node.hasNonNull("error")) {
            return node.get("error").asText();
        }
        if (node != null && node.hasNonNull("message")) {
            return node.get("message").asText();
        }
        return "service indisponible.";
    }

    private String detectStatus(String input) {
        if (containsAny(input, "attente", "pending", "en cours")) {
            return "PENDING";
        }
        if (containsAny(input, "execute", "executes", "executed")) {
            return "EXECUTED";
        }
        if (containsAny(input, "rejete", "rejetes", "rejected", "refuse")) {
            return "REJECTED";
        }
        if (containsAny(input, "annule", "annules", "canceled", "cancelled")) {
            return "CANCELED";
        }
        return null;
    }

    private String extractSearchTerm(String message) {
        String cleaned = message
                .replaceAll("(?i)(montre|affiche|liste|donne|cherche|recherche|tous|toutes|les|des|mes|le|la|un|une)", " ")
                .replaceAll("(?i)(beneficiaires?|s'il te plait|svp|de|du)", " ")
                .replaceAll("[^\\p{L}\\p{N}\\s]", " ")
                .replaceAll("\\s+", " ")
                .trim();
        return cleaned.length() >= 2 ? truncate(cleaned, 60) : "";
    }

    private String welcome() {
        return "Bonjour ! Je suis votre assistant bancaire. Je peux consulter vos beneficiaires "
                + "et vos virements via le protocole MCP.\n\n" + capabilities();
    }

    private String capabilities() {
        return "Voici ce que je peux faire :\n"
                + "- \"Liste mes beneficiaires\"\n"
                + "- \"Cherche le beneficiaire ZOUHARI\"\n"
                + "- \"Combien de beneficiaires ?\"\n"
                + "- \"Liste les virements en attente\"\n"
                + "- \"Statistiques des virements\"\n"
                + "- \"Donne-moi le virement <identifiant>\"\n"
                + "- \"Bénéficiaire avec le RIB 012345678901234567890123\"";
    }

    private boolean containsAny(String input, String... keywords) {
        return Arrays.stream(keywords).anyMatch(input::contains);
    }

    private String normalize(String value) {
        if (value == null) {
            return "";
        }
        String decomposed = Normalizer.normalize(value, Normalizer.Form.NFD);
        return decomposed.replaceAll("\\p{M}", "").toLowerCase(Locale.ROOT);
    }

    private String escape(String value) {
        return value == null ? "" : value.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    private String truncate(String value, int max) {
        return value.length() <= max ? value : value.substring(0, max);
    }

    /** Resultat interne de l'agent : texte de reponse + outils MCP invoques. */
    public record AssistantAnswer(String text, List<String> toolsUsed) {
    }
}
