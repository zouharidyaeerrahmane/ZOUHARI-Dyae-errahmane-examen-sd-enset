package ma.enset.banking.beneficiary.query;

import ma.enset.banking.beneficiary.domain.event.BeneficiaryCreatedEvent;
import ma.enset.banking.beneficiary.domain.event.BeneficiaryDeletedEvent;
import ma.enset.banking.beneficiary.domain.event.BeneficiaryUpdatedEvent;
import org.axonframework.config.ProcessingGroup;
import org.axonframework.eventhandling.EventHandler;
import org.axonframework.eventhandling.ResetHandler;
import org.axonframework.eventhandling.Timestamp;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

/**
 * Projection CQRS : construit le modele de lecture a partir des evenements du domaine.
 * L'annotation {@link ResetHandler} permet de rejouer l'Event Store pour reconstruire
 * la projection (demonstration de la puissance de l'Event Sourcing).
 */
@Component
@ProcessingGroup("beneficiary-projection")
public class BeneficiaryProjection {

    private static final Logger log = LoggerFactory.getLogger(BeneficiaryProjection.class);

    private final BeneficiaryRepository repository;

    public BeneficiaryProjection(BeneficiaryRepository repository) {
        this.repository = repository;
    }

    @EventHandler
    @Transactional
    public void on(BeneficiaryCreatedEvent event, @Timestamp Instant occurredAt) {
        log.info("[projection] BeneficiaryCreatedEvent id={} rib={}", event.id(), mask(event.rib()));
        repository.save(new BeneficiaryEntity(
                event.id(),
                event.nom(),
                event.prenom(),
                event.rib(),
                event.typePersonne(),
                occurredAt
        ));
    }

    @EventHandler
    @Transactional
    public void on(BeneficiaryUpdatedEvent event, @Timestamp Instant occurredAt) {
        log.info("[projection] BeneficiaryUpdatedEvent id={}", event.id());
        repository.findById(event.id()).ifPresent(entity ->
                entity.update(event.nom(), event.prenom(), event.rib(),
                        event.typePersonne(), occurredAt));
    }

    @EventHandler
    @Transactional
    public void on(BeneficiaryDeletedEvent event) {
        log.info("[projection] BeneficiaryDeletedEvent id={}", event.id());
        repository.deleteById(event.id());
    }

    @ResetHandler
    @Transactional
    public void reset() {
        log.warn("[projection] Reinitialisation complete du modele de lecture beneficiaires");
        repository.deleteAllInBatch();
    }

    private String mask(String rib) {
        return rib == null || rib.length() < 4 ? "****" : "****" + rib.substring(rib.length() - 4);
    }
}
