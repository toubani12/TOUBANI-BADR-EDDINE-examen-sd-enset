package toubani.badr.beneficiary.command.web;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import toubani.badr.common.beneficiary.BeneficiaryCommands.CreateBeneficiaryCommand;
import toubani.badr.common.beneficiary.BeneficiaryCommands.DeleteBeneficiaryCommand;
import toubani.badr.common.beneficiary.BeneficiaryCommands.UpdateBeneficiaryCommand;
import toubani.badr.common.beneficiary.PersonType;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/** Partie Command : les requetes HTTP sont traduites en commandes envoyees sur le Command Bus (Axon Server). */
@RestController
@RequestMapping("/api/beneficiaries/commands")
public class BeneficiaryCommandController {

    private final CommandGateway commandGateway;

    public BeneficiaryCommandController(CommandGateway commandGateway) {
        this.commandGateway = commandGateway;
    }

    public record BeneficiaryRequest(@NotBlank String nom, @NotBlank String prenom, @NotBlank String rib,
                                     @NotNull PersonType type) {}

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public CompletableFuture<Map<String, String>> create(@Valid @RequestBody BeneficiaryRequest r) {
        String id = "B-" + UUID.randomUUID().toString().substring(0, 8);
        return commandGateway.<String>send(new CreateBeneficiaryCommand(id, r.nom(), r.prenom(), r.rib(), r.type()))
                .thenApply(createdId -> Map.of("id", createdId));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public CompletableFuture<Map<String, String>> update(@PathVariable String id, @Valid @RequestBody BeneficiaryRequest r) {
        return commandGateway.send(new UpdateBeneficiaryCommand(id, r.nom(), r.prenom(), r.rib(), r.type()))
                .thenApply(x -> Map.of("id", id, "result", "updated"));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public CompletableFuture<Map<String, String>> delete(@PathVariable String id) {
        return commandGateway.send(new DeleteBeneficiaryCommand(id))
                .thenApply(x -> Map.of("id", id, "result", "deleted"));
    }
}
