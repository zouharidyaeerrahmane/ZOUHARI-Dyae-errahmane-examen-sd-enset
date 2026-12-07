package ma.enset.banking.transfer.command;

import jakarta.validation.Valid;
import ma.enset.banking.common.dto.CommandResult;
import ma.enset.banking.common.dto.CreateTransferRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

/**
 * API REST de commande des virements (creation et transitions d'etat).
 */
@RestController
@RequestMapping("/api/transfers")
public class TransferCommandController {

    private final TransferCommandService commandService;

    public TransferCommandController(TransferCommandService commandService) {
        this.commandService = commandService;
    }

    @PostMapping
    public ResponseEntity<CommandResult> create(@Valid @RequestBody CreateTransferRequest request) {
        CommandResult result = commandService.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(result.id()).toUri();
        return ResponseEntity.created(location).body(result);
    }

    @PostMapping("/{id}/execute")
    public ResponseEntity<CommandResult> execute(@PathVariable String id) {
        return ResponseEntity.ok(commandService.execute(id));
    }

    @PostMapping("/{id}/reject")
    public ResponseEntity<CommandResult> reject(@PathVariable String id,
                                                @RequestParam(name = "motif", defaultValue = "Rejet manuel") String motif) {
        return ResponseEntity.ok(commandService.reject(id, motif));
    }

    @PostMapping("/{id}/cancel")
    public ResponseEntity<CommandResult> cancel(@PathVariable String id) {
        return ResponseEntity.ok(commandService.cancel(id));
    }
}
