package toubani.badr.transfer.query.web;

import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.springframework.web.bind.annotation.*;
import toubani.badr.common.transfer.TransferQueries.*;

import java.util.List;
import java.util.concurrent.CompletableFuture;

/** Partie Query : les lectures passent par le Query Bus, jamais par l'agregat. */
@RestController
@RequestMapping("/api/transfers/queries")
public class TransferQueryController {

    private final QueryGateway queryGateway;

    public TransferQueryController(QueryGateway queryGateway) {
        this.queryGateway = queryGateway;
    }

    @GetMapping
    public CompletableFuture<List<TransferDTO>> all(@RequestParam(defaultValue = "") String status) {
        return queryGateway.query(new GetAllTransfersQuery(status), ResponseTypes.instanceOf(TransferList.class))
                .thenApply(TransferList::items);
    }

    @GetMapping("/{id}")
    public CompletableFuture<TransferDTO> byId(@PathVariable String id) {
        return queryGateway.query(new GetTransferByIdQuery(id), ResponseTypes.instanceOf(TransferDTO.class));
    }

    @GetMapping("/beneficiary/{beneficiaryId}")
    public CompletableFuture<List<TransferDTO>> byBeneficiary(@PathVariable String beneficiaryId) {
        return queryGateway.query(new GetTransfersByBeneficiaryQuery(beneficiaryId), ResponseTypes.instanceOf(TransferList.class))
                .thenApply(TransferList::items);
    }
}
