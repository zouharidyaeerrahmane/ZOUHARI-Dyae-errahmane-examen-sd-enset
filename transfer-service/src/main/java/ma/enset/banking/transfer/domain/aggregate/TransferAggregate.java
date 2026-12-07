package ma.enset.banking.transfer.domain.aggregate;

import ma.enset.banking.common.enums.TransferStatus;
import ma.enset.banking.common.enums.TransferType;
import ma.enset.banking.common.exception.BusinessException;
import ma.enset.banking.common.exception.InvalidStateTransitionException;
import ma.enset.banking.common.rib.MoroccanRibValidator;
import ma.enset.banking.transfer.domain.command.CancelTransferCommand;
import ma.enset.banking.transfer.domain.command.CreateTransferCommand;
import ma.enset.banking.transfer.domain.command.ExecuteTransferCommand;
import ma.enset.banking.transfer.domain.command.RejectTransferCommand;
import ma.enset.banking.transfer.domain.event.TransferCanceledEvent;
import ma.enset.banking.transfer.domain.event.TransferCreatedEvent;
import ma.enset.banking.transfer.domain.event.TransferExecutedEvent;
import ma.enset.banking.transfer.domain.event.TransferRejectedEvent;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.spring.stereotype.Aggregate;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.axonframework.modelling.command.AggregateLifecycle.apply;

/**
 * Agregat racine du domaine "Virement" (Event Sourcing).
 *
 * <p>Regles metier :</p>
 * <ul>
 *   <li>montant strictement superieur a 100 DH ;</li>
 *   <li>RIB source valide, beneficiaire et date obligatoires ;</li>
 *   <li>transitions autorisees : PENDING -&gt; EXECUTED | REJECTED | CANCELED ;</li>
 *   <li>les etats EXECUTED, REJECTED et CANCELED sont terminaux.</li>
 * </ul>
 */
@Aggregate
public class TransferAggregate {

    public static final BigDecimal MIN_AMOUNT = new BigDecimal("100.00");

    @AggregateIdentifier
    private String id;
    private String beneficiaryId;
    private String sourceRib;
    private BigDecimal montant;
    private String description;
    private LocalDate date;
    private TransferType type;
    private TransferStatus status;
    private String motifRejet;

    protected TransferAggregate() {
        // requis par Axon
    }

    @CommandHandler
    public TransferAggregate(CreateTransferCommand command) {
        if (command.id() == null || command.id().isBlank()) {
            throw new BusinessException("L'identifiant du virement est obligatoire");
        }
        if (command.beneficiaryId() == null || command.beneficiaryId().isBlank()) {
            throw new BusinessException("Le beneficiaire est obligatoire");
        }
        if (!MoroccanRibValidator.isValidFormat(command.sourceRib())) {
            throw new BusinessException("Le RIB du compte debite doit contenir exactement 24 chiffres");
        }
        if (command.montant() == null || command.montant().compareTo(MIN_AMOUNT) <= 0) {
            throw new BusinessException("Le montant du virement doit etre strictement superieur a 100 DH");
        }
        if (command.date() == null) {
            throw new BusinessException("La date du virement est obligatoire");
        }
        if (command.type() == null) {
            throw new BusinessException("Le type de virement est obligatoire");
        }
        if (command.description() != null && command.description().length() > 255) {
            throw new BusinessException("La description ne peut pas depasser 255 caracteres");
        }
        apply(new TransferCreatedEvent(
                command.id(),
                command.beneficiaryId(),
                command.sourceRib(),
                command.montant(),
                command.description(),
                command.date(),
                command.type()
        ));
    }

    @CommandHandler
    public void handle(ExecuteTransferCommand command) {
        assertTransitionAllowed(TransferStatus.EXECUTED);
        apply(new TransferExecutedEvent(id));
    }

    @CommandHandler
    public void handle(RejectTransferCommand command) {
        assertTransitionAllowed(TransferStatus.REJECTED);
        if (command.motif() == null || command.motif().isBlank()) {
            throw new BusinessException("Le motif de rejet est obligatoire");
        }
        apply(new TransferRejectedEvent(id, command.motif().trim()));
    }

    @CommandHandler
    public void handle(CancelTransferCommand command) {
        assertTransitionAllowed(TransferStatus.CANCELED);
        apply(new TransferCanceledEvent(id));
    }

    private void assertTransitionAllowed(TransferStatus target) {
        if (status == null) {
            throw new BusinessException("Etat du virement inconnu");
        }
        if (!status.canTransitionTo(target)) {
            throw new InvalidStateTransitionException(
                    "Transition interdite : " + status + " -> " + target
                            + " (seul un virement PENDING peut changer d'etat)");
        }
    }

    @EventSourcingHandler
    public void on(TransferCreatedEvent event) {
        this.id = event.id();
        this.beneficiaryId = event.beneficiaryId();
        this.sourceRib = event.sourceRib();
        this.montant = event.montant();
        this.description = event.description();
        this.date = event.date();
        this.type = event.type();
        this.status = TransferStatus.PENDING;
        this.motifRejet = null;
    }

    @EventSourcingHandler
    public void on(TransferExecutedEvent event) {
        this.status = TransferStatus.EXECUTED;
    }

    @EventSourcingHandler
    public void on(TransferRejectedEvent event) {
        this.status = TransferStatus.REJECTED;
        this.motifRejet = event.motif();
    }

    @EventSourcingHandler
    public void on(TransferCanceledEvent event) {
        this.status = TransferStatus.CANCELED;
    }
}
