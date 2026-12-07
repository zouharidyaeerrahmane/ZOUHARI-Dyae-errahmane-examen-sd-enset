package ma.enset.banking.transfer.query;

import ma.enset.banking.common.dto.TransferDto;
import ma.enset.banking.common.enums.TransferStatus;
import ma.enset.banking.common.exception.ResourceNotFoundException;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * API REST de lecture des virements (Query side).
 */
@RestController
@RequestMapping("/api/transfers")
public class TransferQueryController {

    private final TransferRepository repository;

    public TransferQueryController(TransferRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<TransferDto> findAll(@RequestParam(name = "status", required = false) TransferStatus status,
                                     @RequestParam(name = "beneficiaryId", required = false) String beneficiaryId) {
        return repository.search(status, blankToNull(beneficiaryId)).stream()
                .map(this::toDto)
                .toList();
    }

    @GetMapping("/{id}")
    public TransferDto findById(@PathVariable String id) {
        return repository.findById(id)
                .map(this::toDto)
                .orElseThrow(() -> ResourceNotFoundException.of("Virement", id));
    }

    @GetMapping("/by-beneficiary/{beneficiaryId}")
    public List<TransferDto> findByBeneficiary(@PathVariable String beneficiaryId) {
        return repository.findByBeneficiaryIdOrderByCreatedAtDesc(beneficiaryId).stream()
                .map(this::toDto)
                .toList();
    }

    @GetMapping("/statistics")
    public Map<String, Long> statistics() {
        Map<String, Long> stats = new LinkedHashMap<>();
        for (TransferStatus status : TransferStatus.values()) {
            stats.put(status.name(), repository.countByStatus(status));
        }
        stats.put("TOTAL", repository.count());
        return stats;
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value;
    }

    private TransferDto toDto(TransferEntity entity) {
        return new TransferDto(
                entity.getId(),
                entity.getBeneficiaryId(),
                entity.getSourceRib(),
                entity.getMontant(),
                entity.getDescription(),
                entity.getDate(),
                entity.getType(),
                entity.getStatus(),
                entity.getCreatedAt(),
                entity.getUpdatedAt(),
                entity.getMotifRejet()
        );
    }
}
