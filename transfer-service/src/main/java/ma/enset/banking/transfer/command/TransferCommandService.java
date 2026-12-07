package ma.enset.banking.transfer.command;

import ma.enset.banking.common.dto.CommandResult;
import ma.enset.banking.common.dto.CreateTransferRequest;
import ma.enset.banking.common.exception.BusinessException;
import ma.enset.banking.transfer.domain.aggregate.TransferAggregate;
import ma.enset.banking.transfer.domain.balance.BalanceCheckService;
import ma.enset.banking.transfer.domain.command.CancelTransferCommand;
import ma.enset.banking.transfer.domain.command.CreateTransferCommand;
import ma.enset.banking.transfer.domain.command.ExecuteTransferCommand;
import ma.enset.banking.transfer.domain.command.RejectTransferCommand;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.springframework.stereotype.Service;

import java.util.UUID;

/**
 * Service applicatif de la partie commande des virements.
 *
 * <p>Sequence de creation : validation du montant (&gt; 100 DH) -&gt; verification du solde
 * (core banking simule) -&gt; envoi de la commande Axon -&gt; persistance de l'evenement
 * dans l'Event Store -&gt; mise a jour asynchrone de la projection.</p>
 */
@Service
public class TransferCommandService {

    private final CommandGateway commandGateway;
    private final BalanceCheckService balanceCheckService;

    public TransferCommandService(CommandGateway commandGateway, BalanceCheckService balanceCheckService) {
        this.commandGateway = commandGateway;
        this.balanceCheckService = balanceCheckService;
    }

    public CommandResult create(CreateTransferRequest request) {
        if (request.montant() == null || request.montant().compareTo(TransferAggregate.MIN_AMOUNT) <= 0) {
            throw new BusinessException("Le montant du virement doit etre strictement superieur a 100 DH");
        }
        balanceCheckService.checkSufficientBalance(request.sourceRib(), request.montant());
        String id = UUID.randomUUID().toString();
        commandGateway.sendAndWait(new CreateTransferCommand(
                id,
                request.beneficiaryId(),
                request.sourceRib(),
                request.montant(),
                request.description(),
                request.date(),
                request.type()
        ));
        return new CommandResult(id, "Virement cree avec succes (etat PENDING)");
    }

    public CommandResult execute(String id) {
        commandGateway.sendAndWait(new ExecuteTransferCommand(id));
        return new CommandResult(id, "Virement execute avec succes");
    }

    public CommandResult reject(String id, String motif) {
        commandGateway.sendAndWait(new RejectTransferCommand(id, motif));
        return new CommandResult(id, "Virement rejete");
    }

    public CommandResult cancel(String id) {
        commandGateway.sendAndWait(new CancelTransferCommand(id));
        return new CommandResult(id, "Virement annule");
    }
}
