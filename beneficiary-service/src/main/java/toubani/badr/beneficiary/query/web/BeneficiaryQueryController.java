package toubani.badr.beneficiary.query.web;

import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.springframework.web.bind.annotation.*;
import toubani.badr.common.beneficiary.BeneficiaryQueries.BeneficiaryDTO;
import toubani.badr.common.beneficiary.BeneficiaryQueries.BeneficiaryList;
import toubani.badr.common.beneficiary.BeneficiaryQueries.GetAllBeneficiariesQuery;
import toubani.badr.common.beneficiary.BeneficiaryQueries.GetBeneficiaryByIdQuery;

import java.util.List;
import java.util.concurrent.CompletableFuture;

/** Partie Query : les lectures passent par le Query Bus, jamais par l'agregat. */
@RestController
@RequestMapping("/api/beneficiaries/queries")
public class BeneficiaryQueryController {

    private final QueryGateway queryGateway;

    public BeneficiaryQueryController(QueryGateway queryGateway) {
        this.queryGateway = queryGateway;
    }

    @GetMapping
    public CompletableFuture<List<BeneficiaryDTO>> all(@RequestParam(defaultValue = "") String keyword) {
        return queryGateway.query(new GetAllBeneficiariesQuery(keyword), ResponseTypes.instanceOf(BeneficiaryList.class))
                .thenApply(BeneficiaryList::items);
    }

    @GetMapping("/{id}")
    public CompletableFuture<BeneficiaryDTO> byId(@PathVariable String id) {
        return queryGateway.query(new GetBeneficiaryByIdQuery(id), ResponseTypes.instanceOf(BeneficiaryDTO.class));
    }
}
