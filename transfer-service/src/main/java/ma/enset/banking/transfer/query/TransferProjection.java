package ma.enset.banking.transfer.query;

import ma.enset.banking.common.enums.TransferStatus;
import ma.enset.banking.transfer.domain.event.TransferCanceledEvent;
import ma.enset.banking.transfer.domain.event.TransferCreatedEvent;
import ma.enset.banking.transfer.domain.event.TransferExecutedEvent;
import ma.enset.banking.transfer.domain.event.TransferRejectedEvent;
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
 * Projection CQRS du domaine virements : l'etat courant est deduit du flux d'evenements.
 */
@Component
@ProcessingGroup("transfer-projection")
public class TransferProjection {

    private static final Logger log = LoggerFactory.getLogger(TransferProjection.class);

    private final TransferRepository repository;

    public TransferProjection(TransferRepository repository) {
        this.repository = repository;
    }

    @EventHandler
    @Transactional
    public void on(TransferCreatedEvent event, @Timestamp Instant occurredAt) {
        log.info("[projection] TransferCreatedEvent id={} montant={}", event.id(), event.montant());
        repository.save(new TransferEntity(
                event.id(), event.beneficiaryId(), event.sourceRib(), event.montant(),
                event.description(), event.date(), event.type(), occurredAt));
    }

    @EventHandler
    @Transactional
    public void on(TransferExecutedEvent event, @Timestamp Instant occurredAt) {
        log.info("[projection] TransferExecutedEvent id={}", event.id());
        repository.findById(event.id()).ifPresent(entity ->
                entity.changeStatus(TransferStatus.EXECUTED, null, occurredAt));
    }

    @EventHandler
    @Transactional
    public void on(TransferRejectedEvent event, @Timestamp Instant occurredAt) {
        log.info("[projection] TransferRejectedEvent id={} motif={}", event.id(), event.motif());
        repository.findById(event.id()).ifPresent(entity ->
                entity.changeStatus(TransferStatus.REJECTED, event.motif(), occurredAt));
    }

    @EventHandler
    @Transactional
    public void on(TransferCanceledEvent event, @Timestamp Instant occurredAt) {
        log.info("[projection] TransferCanceledEvent id={}", event.id());
        repository.findById(event.id()).ifPresent(entity ->
                entity.changeStatus(TransferStatus.CANCELED, null, occurredAt));
    }

    @ResetHandler
    @Transactional
    public void reset() {
        log.warn("[projection] Reinitialisation complete du modele de lecture virements");
        repository.deleteAllInBatch();
    }
}
