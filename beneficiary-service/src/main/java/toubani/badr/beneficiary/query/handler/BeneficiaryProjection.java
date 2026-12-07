package toubani.badr.beneficiary.query.handler;

import lombok.extern.slf4j.Slf4j;
import org.axonframework.config.ProcessingGroup;
import org.axonframework.eventhandling.EventHandler;
import org.axonframework.eventhandling.ResetHandler;
import org.axonframework.eventhandling.Timestamp;
import org.axonframework.queryhandling.QueryHandler;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import toubani.badr.beneficiary.query.entity.Beneficiary;
import toubani.badr.beneficiary.query.repository.BeneficiaryRepository;
import toubani.badr.common.beneficiary.BeneficiaryEvents.BeneficiaryCreatedEvent;
import toubani.badr.common.beneficiary.BeneficiaryEvents.BeneficiaryDeletedEvent;
import toubani.badr.common.beneficiary.BeneficiaryEvents.BeneficiaryUpdatedEvent;
import toubani.badr.common.beneficiary.BeneficiaryQueries.BeneficiaryDTO;
import toubani.badr.common.beneficiary.BeneficiaryQueries.BeneficiaryList;
import toubani.badr.common.beneficiary.BeneficiaryQueries.GetAllBeneficiariesQuery;
import toubani.badr.common.beneficiary.BeneficiaryQueries.GetBeneficiaryByIdQuery;

import java.time.Instant;
import java.util.List;

/**
 * Partie Query : met a jour la base de lecture a chaque evenement et repond aux requetes du Query Bus.
 * Le tracking processor "beneficiaries" peut etre rejoue (reset) pour reconstruire la base depuis l'Event Store.
 */
@Service
@Slf4j
@ProcessingGroup("beneficiaries")
@Transactional
public class BeneficiaryProjection {

    private final BeneficiaryRepository repository;

    public BeneficiaryProjection(BeneficiaryRepository repository) {
        this.repository = repository;
    }

    @EventHandler
    public void on(BeneficiaryCreatedEvent e, @Timestamp Instant ts) {
        log.info("Projection <- BeneficiaryCreatedEvent {}", e.id());
        repository.save(Beneficiary.builder().id(e.id()).nom(e.nom()).prenom(e.prenom()).rib(e.rib())
                .type(e.type()).createdAt(ts).updatedAt(ts).build());
    }

    @EventHandler
    public void on(BeneficiaryUpdatedEvent e, @Timestamp Instant ts) {
        log.info("Projection <- BeneficiaryUpdatedEvent {}", e.id());
        Beneficiary b = repository.findById(e.id()).orElseThrow();
        b.setNom(e.nom());
        b.setPrenom(e.prenom());
        b.setRib(e.rib());
        b.setType(e.type());
        b.setUpdatedAt(ts);
    }

    @EventHandler
    public void on(BeneficiaryDeletedEvent e) {
        log.info("Projection <- BeneficiaryDeletedEvent {}", e.id());
        repository.deleteById(e.id());
    }

    @ResetHandler
    public void reset() {
        repository.deleteAll();
    }

    @QueryHandler
    @Transactional(readOnly = true)
    public BeneficiaryList handle(GetAllBeneficiariesQuery q) {
        String k = q.keyword() == null ? "" : q.keyword().trim();
        List<Beneficiary> found = k.isEmpty() ? repository.findAll()
                : repository.findByNomContainingIgnoreCaseOrPrenomContainingIgnoreCaseOrRibContaining(k, k, k);
        return new BeneficiaryList(found.stream().map(BeneficiaryProjection::toDto).toList());
    }

    @QueryHandler
    @Transactional(readOnly = true)
    public BeneficiaryDTO handle(GetBeneficiaryByIdQuery q) {
        return repository.findById(q.id()).map(BeneficiaryProjection::toDto)
                .orElseThrow(() -> new IllegalArgumentException("Beneficiaire introuvable : " + q.id()));
    }

    private static BeneficiaryDTO toDto(Beneficiary b) {
        return new BeneficiaryDTO(b.getId(), b.getNom(), b.getPrenom(), b.getRib(), b.getType(),
                String.valueOf(b.getCreatedAt()), String.valueOf(b.getUpdatedAt()));
    }
}
