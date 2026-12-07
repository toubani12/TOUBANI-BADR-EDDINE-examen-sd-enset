package toubani.badr.beneficiaryservice.query.handlers;

import org.axonframework.queryhandling.QueryHandler;
import org.springframework.stereotype.Component;
import toubani.badr.beneficiaryservice.query.dtos.BeneficiaryDTO;
import toubani.badr.beneficiaryservice.query.dtos.BeneficiaryList;
import toubani.badr.beneficiaryservice.query.repositories.BeneficiaryRepository;
import toubani.badr.commonapi.beneficiary.queries.GetAllBeneficiariesQuery;
import toubani.badr.commonapi.beneficiary.queries.GetBeneficiaryByIdQuery;
import toubani.badr.commonapi.exceptions.BusinessException;

@Component
public class BeneficiaryQueryHandler {

    private final BeneficiaryRepository repository;

    public BeneficiaryQueryHandler(BeneficiaryRepository repository) {
        this.repository = repository;
    }

    @QueryHandler
    public BeneficiaryList on(GetAllBeneficiariesQuery query) {
        String keyword = query.keyword() == null ? "" : query.keyword().trim();
        var beneficiaries = keyword.isEmpty()
                ? repository.findAll()
                : repository.findByNomContainingIgnoreCaseOrPrenomContainingIgnoreCaseOrRibContaining(keyword, keyword, keyword);
        return new BeneficiaryList(beneficiaries.stream().map(BeneficiaryDTO::from).toList());
    }

    @QueryHandler
    public BeneficiaryDTO on(GetBeneficiaryByIdQuery query) {
        return repository.findById(query.id())
                .map(BeneficiaryDTO::from)
                .orElseThrow(() -> new BusinessException("Bénéficiaire introuvable : " + query.id()));
    }
}
