package ma.enset.banking.transfer.mcp;

import ma.enset.banking.common.dto.TransferDto;
import ma.enset.banking.common.enums.TransferStatus;
import ma.enset.banking.common.exception.ResourceNotFoundException;
import ma.enset.banking.transfer.query.TransferEntity;
import ma.enset.banking.transfer.query.TransferRepository;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Serveur MCP du service virements : expose la lecture des virements (outils MCP)
 * a l'assistant conversationnel.
 */
@Component
public class TransferMcpTools {

    private final TransferRepository repository;

    public TransferMcpTools(TransferRepository repository) {
        this.repository = repository;
    }

    @Tool(name = "list_transfers",
            description = "Liste les virements, avec filtrage optionnel par etat (PENDING, EXECUTED, REJECTED, CANCELED) et par beneficiaire.")
    public List<TransferDto> listTransfers(
            @ToolParam(description = "Etat du virement : PENDING, EXECUTED, REJECTED ou CANCELED (optionnel)", required = false)
            String status,
            @ToolParam(description = "Identifiant UUID du beneficiaire (optionnel)", required = false)
            String beneficiaryId) {
        TransferStatus transferStatus = parseStatus(status);
        String beneficiary = (beneficiaryId == null || beneficiaryId.isBlank()) ? null : beneficiaryId.trim();
        return repository.search(transferStatus, beneficiary).stream().map(this::toDto).toList();
    }

    @Tool(name = "get_transfer",
            description = "Retourne le detail d'un virement a partir de son identifiant.")
    public TransferDto getTransfer(
            @ToolParam(description = "Identifiant UUID du virement") String id) {
        return repository.findById(id).map(this::toDto)
                .orElseThrow(() -> ResourceNotFoundException.of("Virement", id));
    }

    @Tool(name = "transfer_statistics",
            description = "Retourne le nombre de virements par etat (PENDING, EXECUTED, REJECTED, CANCELED) et le total.")
    public Map<String, Long> transferStatistics() {
        Map<String, Long> stats = new LinkedHashMap<>();
        for (TransferStatus status : TransferStatus.values()) {
            stats.put(status.name(), repository.countByStatus(status));
        }
        stats.put("TOTAL", repository.count());
        return stats;
    }

    @Tool(name = "find_transfers_by_beneficiary",
            description = "Liste tous les virements associes a un beneficiaire donne.")
    public List<TransferDto> findTransfersByBeneficiary(
            @ToolParam(description = "Identifiant UUID du beneficiaire") String beneficiaryId) {
        return repository.findByBeneficiaryIdOrderByCreatedAtDesc(beneficiaryId).stream()
                .map(this::toDto).toList();
    }

    private TransferStatus parseStatus(String status) {
        if (status == null || status.isBlank()) {
            return null;
        }
        try {
            return TransferStatus.valueOf(status.trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException("Etat invalide : " + status
                    + ". Valeurs possibles : PENDING, EXECUTED, REJECTED, CANCELED");
        }
    }

    private TransferDto toDto(TransferEntity entity) {
        return new TransferDto(
                entity.getId(), entity.getBeneficiaryId(), entity.getSourceRib(), entity.getMontant(),
                entity.getDescription(), entity.getDate(), entity.getType(), entity.getStatus(),
                entity.getCreatedAt(), entity.getUpdatedAt(), entity.getMotifRejet());
    }
}
