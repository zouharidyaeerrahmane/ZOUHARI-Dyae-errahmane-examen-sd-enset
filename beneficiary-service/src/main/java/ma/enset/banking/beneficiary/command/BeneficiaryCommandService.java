package ma.enset.banking.beneficiary.command;

import ma.enset.banking.beneficiary.domain.command.CreateBeneficiaryCommand;
import ma.enset.banking.beneficiary.domain.command.DeleteBeneficiaryCommand;
import ma.enset.banking.beneficiary.domain.command.UpdateBeneficiaryCommand;
import ma.enset.banking.beneficiary.domain.rib.RibValidationService;
import ma.enset.banking.beneficiary.query.RibExistsQuery;
import ma.enset.banking.common.dto.CommandResult;
import ma.enset.banking.common.dto.CreateBeneficiaryRequest;
import ma.enset.banking.common.dto.UpdateBeneficiaryRequest;
import ma.enset.banking.common.exception.BusinessException;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.queryhandling.QueryGateway;
import org.springframework.stereotype.Service;

import java.util.UUID;

/**
 * Service applicatif de la partie commande (CQRS write side).
 * Il orchestre : validation RIB (service bancaire simule) -> verification d'unicite
 * (modele de lecture) -> envoi de la commande a l'agregat via Axon.
 */
@Service
public class BeneficiaryCommandService {

    private final CommandGateway commandGateway;
    private final QueryGateway queryGateway;
    private final RibValidationService ribValidationService;

    public BeneficiaryCommandService(CommandGateway commandGateway,
                                     QueryGateway queryGateway,
                                     RibValidationService ribValidationService) {
        this.commandGateway = commandGateway;
        this.queryGateway = queryGateway;
        this.ribValidationService = ribValidationService;
    }

    public CommandResult create(CreateBeneficiaryRequest request) {
        ribValidationService.validate(request.rib());
        ensureRibIsUnique(request.rib(), null);
        String id = UUID.randomUUID().toString();
        commandGateway.sendAndWait(new CreateBeneficiaryCommand(
                id, request.nom(), request.prenom(), request.rib(), request.typePersonne()));
        return new CommandResult(id, "Beneficiaire cree avec succes");
    }

    public CommandResult update(String id, UpdateBeneficiaryRequest request) {
        ribValidationService.validate(request.rib());
        ensureRibIsUnique(request.rib(), id);
        commandGateway.sendAndWait(new UpdateBeneficiaryCommand(
                id, request.nom(), request.prenom(), request.rib(), request.typePersonne()));
        return new CommandResult(id, "Beneficiaire mis a jour avec succes");
    }

    public CommandResult delete(String id) {
        commandGateway.sendAndWait(new DeleteBeneficiaryCommand(id));
        return new CommandResult(id, "Beneficiaire supprime avec succes");
    }

    private void ensureRibIsUnique(String rib, String excludedId) {
        Boolean exists = queryGateway.query(new RibExistsQuery(rib, excludedId), Boolean.class).join();
        if (Boolean.TRUE.equals(exists)) {
            throw new BusinessException("Un beneficiaire avec le RIB " + rib + " existe deja");
        }
    }
}
