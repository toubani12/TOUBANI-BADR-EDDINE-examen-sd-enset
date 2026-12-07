package toubani.badr.beneficiaryservice.query.controllers;

import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.springframework.web.bind.annotation.*;
import toubani.badr.beneficiaryservice.query.dtos.BeneficiaryDTO;
import toubani.badr.beneficiaryservice.query.dtos.BeneficiaryList;
import toubani.badr.commonapi.beneficiary.queries.GetAllBeneficiariesQuery;
import toubani.badr.commonapi.beneficiary.queries.GetBeneficiaryByIdQuery;

import java.util.List;

@RestController
@RequestMapping("/api/beneficiaries/queries")
public class BeneficiaryQueryController {

    private final QueryGateway queryGateway;

    public BeneficiaryQueryController(QueryGateway queryGateway) {
        this.queryGateway = queryGateway;
    }

    @GetMapping
    public List<BeneficiaryDTO> all(@RequestParam(defaultValue = "") String keyword) {
        return queryGateway.query(new GetAllBeneficiariesQuery(keyword),
                ResponseTypes.instanceOf(BeneficiaryList.class)).join().items();
    }

    @GetMapping("/{id}")
    public BeneficiaryDTO byId(@PathVariable String id) {
        return queryGateway.query(new GetBeneficiaryByIdQuery(id),
                ResponseTypes.instanceOf(BeneficiaryDTO.class)).join();
    }
}
