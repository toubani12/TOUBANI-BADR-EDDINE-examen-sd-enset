package toubani.badr.beneficiaryservice.command.controllers;

import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.eventsourcing.eventstore.EventStore;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import toubani.badr.beneficiaryservice.command.dtos.BeneficiaryRequestDTO;
import toubani.badr.commonapi.beneficiary.commands.CreateBeneficiaryCommand;
import toubani.badr.commonapi.beneficiary.commands.DeleteBeneficiaryCommand;
import toubani.badr.commonapi.beneficiary.commands.UpdateBeneficiaryCommand;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/beneficiaries/commands")
public class BeneficiaryCommandController {

    private final CommandGateway commandGateway;
    private final EventStore eventStore;

    public BeneficiaryCommandController(CommandGateway commandGateway, EventStore eventStore) {
        this.commandGateway = commandGateway;
        this.eventStore = eventStore;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, String> create(@RequestBody BeneficiaryRequestDTO request) {
        String id = UUID.randomUUID().toString();
        commandGateway.sendAndWait(new CreateBeneficiaryCommand(
                id, request.nom(), request.prenom(), request.rib(), request.type()));
        return Map.of("id", id);
    }

    @PutMapping("/{id}")
    public Map<String, String> update(@PathVariable String id, @RequestBody BeneficiaryRequestDTO request) {
        commandGateway.sendAndWait(new UpdateBeneficiaryCommand(
                id, request.nom(), request.prenom(), request.rib(), request.type()));
        return Map.of("id", id);
    }

    @DeleteMapping("/{id}")
    public Map<String, String> delete(@PathVariable String id) {
        commandGateway.sendAndWait(new DeleteBeneficiaryCommand(id));
        return Map.of("id", id);
    }

    /**
     * Event Sourcing: shows the stream of events stored for one aggregate.
     */
    @GetMapping("/events/{id}")
    public List<Map<String, Object>> events(@PathVariable String id) {
        return eventStore.readEvents(id).asStream().map(message -> {
            Map<String, Object> event = new LinkedHashMap<>();
            event.put("sequence", message.getSequenceNumber());
            event.put("type", message.getPayloadType().getSimpleName());
            event.put("timestamp", message.getTimestamp().toString());
            event.put("payload", message.getPayload());
            return event;
        }).toList();
    }
}
