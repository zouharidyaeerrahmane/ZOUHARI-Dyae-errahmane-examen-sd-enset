package ma.enset.banking.beneficiary.domain.aggregate;

import ma.enset.banking.beneficiary.domain.command.CreateBeneficiaryCommand;
import ma.enset.banking.beneficiary.domain.command.DeleteBeneficiaryCommand;
import ma.enset.banking.beneficiary.domain.command.UpdateBeneficiaryCommand;
import ma.enset.banking.beneficiary.domain.event.BeneficiaryCreatedEvent;
import ma.enset.banking.beneficiary.domain.event.BeneficiaryDeletedEvent;
import ma.enset.banking.beneficiary.domain.event.BeneficiaryUpdatedEvent;
import ma.enset.banking.common.rib.MoroccanRibValidator;
import ma.enset.banking.common.enums.PersonType;
import ma.enset.banking.common.exception.BusinessException;
import ma.enset.banking.common.exception.InvalidRibException;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.spring.stereotype.Aggregate;

import static org.axonframework.modelling.command.AggregateLifecycle.apply;

/**
 * Agregat racine du domaine "Beneficiaire" (pattern Event Sourcing).
 *
 * <p>L'etat de l'agregat est reconstruit exclusivement a partir des evenements.
 * Les regles metier sont verifiees dans les handlers de commandes : donnees
 * obligatoires, coherence du RIB (format + cle) et cycle de vie (pas de mise a jour
 * d'un beneficiaire supprime).</p>
 */
@Aggregate
public class BeneficiaryAggregate {

    @AggregateIdentifier
    private String id;
    private String nom;
    private String prenom;
    private String rib;
    private PersonType typePersonne;
    private boolean deleted;

    protected BeneficiaryAggregate() {
        // requis par Axon pour la reconstruction par event sourcing
    }

    @CommandHandler
    public BeneficiaryAggregate(CreateBeneficiaryCommand command) {
        validate(command.id(), command.nom(), command.prenom(), command.rib(), command.typePersonne());
        apply(new BeneficiaryCreatedEvent(
                command.id(),
                command.nom().trim(),
                command.prenom().trim(),
                command.rib(),
                command.typePersonne()
        ));
    }

    @CommandHandler
    public void handle(UpdateBeneficiaryCommand command) {
        assertActive("mise a jour");
        validate(command.id(), command.nom(), command.prenom(), command.rib(), command.typePersonne());
        apply(new BeneficiaryUpdatedEvent(
                id,
                command.nom().trim(),
                command.prenom().trim(),
                command.rib(),
                command.typePersonne()
        ));
    }

    @CommandHandler
    public void handle(DeleteBeneficiaryCommand command) {
        assertActive("suppression");
        apply(new BeneficiaryDeletedEvent(id));
    }

    @EventSourcingHandler
    public void on(BeneficiaryCreatedEvent event) {
        this.id = event.id();
        this.nom = event.nom();
        this.prenom = event.prenom();
        this.rib = event.rib();
        this.typePersonne = event.typePersonne();
        this.deleted = false;
    }

    @EventSourcingHandler
    public void on(BeneficiaryUpdatedEvent event) {
        this.nom = event.nom();
        this.prenom = event.prenom();
        this.rib = event.rib();
        this.typePersonne = event.typePersonne();
    }

    @EventSourcingHandler
    public void on(BeneficiaryDeletedEvent event) {
        this.deleted = true;
    }

    private void assertActive(String operation) {
        if (deleted) {
            throw new BusinessException("Operation '" + operation + "' impossible : le beneficiaire est supprime");
        }
    }

    private void validate(String id, String nom, String prenom, String rib, PersonType typePersonne) {
        if (id == null || id.isBlank()) {
            throw new BusinessException("L'identifiant du beneficiaire est obligatoire");
        }
        if (nom == null || nom.isBlank() || nom.trim().length() < 2) {
            throw new BusinessException("Le nom doit contenir au moins 2 caracteres");
        }
        if (prenom == null || prenom.isBlank() || prenom.trim().length() < 2) {
            throw new BusinessException("Le prenom doit contenir au moins 2 caracteres");
        }
        if (typePersonne == null) {
            throw new BusinessException("Le type de personne est obligatoire");
        }
        if (!MoroccanRibValidator.isValidFormat(rib)) {
            throw new InvalidRibException("Le RIB doit contenir exactement 24 chiffres");
        }
        if (!MoroccanRibValidator.hasValidKey(rib)) {
            throw new InvalidRibException("Cle RIB invalide : le RIB ne respecte pas la regle modulo 97");
        }
    }
}
