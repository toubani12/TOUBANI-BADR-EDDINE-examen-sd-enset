package toubani.badr.transfer.command.web;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import toubani.badr.common.transfer.TransferCommands.CancelTransferCommand;
import toubani.badr.common.transfer.TransferCommands.CreateTransferCommand;
import toubani.badr.common.transfer.TransferCommands.ExecuteTransferCommand;
import toubani.badr.common.transfer.TransferCommands.RejectTransferCommand;
import toubani.badr.common.transfer.TransferType;

import java.math.BigDecimal;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/** Partie Command : creation des virements et changements d'etat, envoyes sur le Command Bus. */
@RestController
@RequestMapping("/api/transfers/commands")
public class TransferCommandController {

    private final CommandGateway commandGateway;

    public TransferCommandController(CommandGateway commandGateway) {
        this.commandGateway = commandGateway;
    }

    public record TransferRequest(@NotBlank String beneficiaryId, @NotBlank String ribSource, @NotNull BigDecimal montant,
                                  String description, @NotNull TransferType type) {}

    public record RejectRequest(String reason) {}

    @PostMapping
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public CompletableFuture<Map<String, String>> create(@Valid @RequestBody TransferRequest r) {
        String id = "T-" + UUID.randomUUID().toString().substring(0, 8);
        return commandGateway.<String>send(new CreateTransferCommand(id, r.beneficiaryId(), r.ribSource(), r.montant(),
                        r.description(), r.type()))
                .thenApply(createdId -> Map.of("id", createdId));
    }

    @PutMapping("/{id}/execute")
    @PreAuthorize("hasRole('ADMIN')")
    public CompletableFuture<Map<String, String>> execute(@PathVariable String id) {
        return commandGateway.send(new ExecuteTransferCommand(id)).thenApply(x -> Map.of("id", id, "status", "EXECUTED"));
    }

    @PutMapping("/{id}/reject")
    @PreAuthorize("hasRole('ADMIN')")
    public CompletableFuture<Map<String, String>> reject(@PathVariable String id, @RequestBody(required = false) RejectRequest r) {
        return commandGateway.send(new RejectTransferCommand(id, r == null ? null : r.reason()))
                .thenApply(x -> Map.of("id", id, "status", "REJECTED"));
    }

    @PutMapping("/{id}/cancel")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public CompletableFuture<Map<String, String>> cancel(@PathVariable String id) {
        return commandGateway.send(new CancelTransferCommand(id)).thenApply(x -> Map.of("id", id, "status", "CANCELED"));
    }
}
