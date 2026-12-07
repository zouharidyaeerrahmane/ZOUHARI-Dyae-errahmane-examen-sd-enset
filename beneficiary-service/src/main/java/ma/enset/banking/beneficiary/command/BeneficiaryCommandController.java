package ma.enset.banking.beneficiary.command;

import jakarta.validation.Valid;
import ma.enset.banking.common.dto.CommandResult;
import ma.enset.banking.common.dto.CreateBeneficiaryRequest;
import ma.enset.banking.common.dto.UpdateBeneficiaryRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

/**
 * API REST de commande des beneficiaires.
 * Chaque ecriture produit un evenement persiste dans l'Event Store (Axon Server).
 */
@RestController
@RequestMapping("/api/beneficiaries")
public class BeneficiaryCommandController {

    private final BeneficiaryCommandService commandService;

    public BeneficiaryCommandController(BeneficiaryCommandService commandService) {
        this.commandService = commandService;
    }

    @PostMapping
    public ResponseEntity<CommandResult> create(@Valid @RequestBody CreateBeneficiaryRequest request) {
        CommandResult result = commandService.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(result.id()).toUri();
        return ResponseEntity.created(location).body(result);
    }

    @PutMapping("/{id}")
    public ResponseEntity<CommandResult> update(@PathVariable String id,
                                                @Valid @RequestBody UpdateBeneficiaryRequest request) {
        return ResponseEntity.ok(commandService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<CommandResult> delete(@PathVariable String id) {
        return new ResponseEntity<>(commandService.delete(id), HttpStatus.OK);
    }
}
