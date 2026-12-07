package ma.enset.banking.beneficiary.mcp;

import ma.enset.banking.beneficiary.query.BeneficiaryEntity;
import ma.enset.banking.beneficiary.query.BeneficiaryRepository;
import ma.enset.banking.common.dto.BeneficiaryDto;
import ma.enset.banking.common.exception.ResourceNotFoundException;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Serveur MCP du service beneficiaires : expose la partie lecture (Query side)
 * a l'assistant conversationnel sous forme d'outils (tools) MCP.
 *
 * <p>Le chatbot ne dialogue jamais directement avec la base : il invoque ces outils
 * via le protocole MCP (JSON-RPC), ce qui isole le service metier de l'IA.</p>
 */
@Component
public class BeneficiaryMcpTools {

    private final BeneficiaryRepository repository;

    public BeneficiaryMcpTools(BeneficiaryRepository repository) {
        this.repository = repository;
    }

    @Tool(name = "list_beneficiaries",
            description = "Liste les beneficiaires de la banque. Le parametre query permet de filtrer par nom, prenom ou RIB.")
    public List<BeneficiaryDto> listBeneficiaries(
            @ToolParam(description = "Texte de recherche (nom, prenom ou RIB). Laisser vide pour tout lister.", required = false)
            String query) {
        List<BeneficiaryEntity> entities = (query == null || query.isBlank())
                ? repository.findAllByOrderByNomAscPrenomAsc()
                : repository.search(query.trim());
        return entities.stream().map(this::toDto).toList();
    }

    @Tool(name = "get_beneficiary",
            description = "Retourne les informations detaillees d'un beneficiaire a partir de son identifiant.")
    public BeneficiaryDto getBeneficiary(
            @ToolParam(description = "Identifiant UUID du beneficiaire") String id) {
        return repository.findById(id).map(this::toDto)
                .orElseThrow(() -> ResourceNotFoundException.of("Beneficiaire", id));
    }

    @Tool(name = "count_beneficiaries",
            description = "Retourne le nombre total de beneficiaires enregistres.")
    public long countBeneficiaries() {
        return repository.count();
    }

    @Tool(name = "find_beneficiary_by_rib",
            description = "Retourne le beneficiaire associe a un RIB (24 chiffres).")
    public BeneficiaryDto findBeneficiaryByRib(
            @ToolParam(description = "RIB a 24 chiffres") String rib) {
        return repository.findByRib(rib).map(this::toDto)
                .orElseThrow(() -> ResourceNotFoundException.of("Beneficiaire (RIB)", rib));
    }

    private BeneficiaryDto toDto(BeneficiaryEntity entity) {
        return new BeneficiaryDto(
                entity.getId(), entity.getNom(), entity.getPrenom(), entity.getRib(),
                entity.getTypePersonne(), entity.getCreatedAt(), entity.getUpdatedAt());
    }
}
