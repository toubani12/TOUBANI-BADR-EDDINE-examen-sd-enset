package toubani.badr.beneficiaryservice.query.handlers;

import org.axonframework.config.ProcessingGroup;
import org.axonframework.eventhandling.EventHandler;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import toubani.badr.beneficiaryservice.query.entities.Beneficiary;
import toubani.badr.beneficiaryservice.query.repositories.BeneficiaryRepository;
import toubani.badr.commonapi.beneficiary.events.BeneficiaryCreatedEvent;
import toubani.badr.commonapi.beneficiary.events.BeneficiaryDeletedEvent;
import toubani.badr.commonapi.beneficiary.events.BeneficiaryUpdatedEvent;

/**
 * Keeps the read model (H2) in sync with the events published by the aggregate.
 */
@Component
@ProcessingGroup("beneficiary-projection")
@Transactional
public class BeneficiaryProjection {

    private final BeneficiaryRepository repository;

    public BeneficiaryProjection(BeneficiaryRepository repository) {
        this.repository = repository;
    }

    @EventHandler
    public void on(BeneficiaryCreatedEvent event) {
        repository.save(new Beneficiary(event.id(), event.nom(), event.prenom(), event.rib(), event.type()));
    }

    @EventHandler
    public void on(BeneficiaryUpdatedEvent event) {
        repository.findById(event.id()).ifPresent(beneficiary -> {
            beneficiary.setNom(event.nom());
            beneficiary.setPrenom(event.prenom());
            beneficiary.setRib(event.rib());
            beneficiary.setType(event.type());
            repository.save(beneficiary);
        });
    }

    @EventHandler
    public void on(BeneficiaryDeletedEvent event) {
        repository.deleteById(event.id());
    }
}
