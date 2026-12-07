package ma.enset.banking.beneficiary.query;

import ma.enset.banking.common.dto.BeneficiaryDto;
import ma.enset.banking.common.exception.ResourceNotFoundException;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * API REST de lecture (Query side) : lecture directe du modele de lecture projete.
 */
@RestController
@RequestMapping("/api/beneficiaries")
public class BeneficiaryQueryController {

    private final BeneficiaryRepository repository;

    public BeneficiaryQueryController(BeneficiaryRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<BeneficiaryDto> findAll(@RequestParam(name = "q", required = false) String q) {
        List<BeneficiaryEntity> entities = (q == null || q.isBlank())
                ? repository.findAllByOrderByNomAscPrenomAsc()
                : repository.search(q.trim());
        return entities.stream().map(this::toDto).toList();
    }

    @GetMapping("/{id}")
    public BeneficiaryDto findById(@PathVariable String id) {
        return repository.findById(id)
                .map(this::toDto)
                .orElseThrow(() -> ResourceNotFoundException.of("Beneficiaire", id));
    }

    @GetMapping("/rib/{rib}")
    public BeneficiaryDto findByRib(@PathVariable String rib) {
        return repository.findByRib(rib)
                .map(this::toDto)
                .orElseThrow(() -> ResourceNotFoundException.of("Beneficiaire (RIB)", rib));
    }

    @GetMapping("/count")
    public long count() {
        return repository.count();
    }

    private BeneficiaryDto toDto(BeneficiaryEntity entity) {
        return new BeneficiaryDto(
                entity.getId(),
                entity.getNom(),
                entity.getPrenom(),
                entity.getRib(),
                entity.getTypePersonne(),
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }
}
