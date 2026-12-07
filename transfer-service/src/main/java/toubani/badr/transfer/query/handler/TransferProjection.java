package toubani.badr.transfer.query.handler;

import lombok.extern.slf4j.Slf4j;
import org.axonframework.config.ProcessingGroup;
import org.axonframework.eventhandling.EventHandler;
import org.axonframework.eventhandling.ResetHandler;
import org.axonframework.eventhandling.Timestamp;
import org.axonframework.queryhandling.QueryHandler;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import toubani.badr.common.transfer.TransferEvents.TransferCanceledEvent;
import toubani.badr.common.transfer.TransferEvents.TransferCreatedEvent;
import toubani.badr.common.transfer.TransferEvents.TransferExecutedEvent;
import toubani.badr.common.transfer.TransferEvents.TransferRejectedEvent;
import toubani.badr.common.transfer.TransferQueries.*;
import toubani.badr.common.transfer.TransferStatus;
import toubani.badr.transfer.query.entity.Transfer;
import toubani.badr.transfer.query.repository.TransferRepository;

import java.time.Instant;
import java.util.List;

/**
 * Partie Query : met a jour la base de lecture a chaque evenement et repond aux requetes du Query Bus.
 * La date du virement est l'horodatage de l'evenement TransferCreatedEvent dans l'Event Store.
 */
@Service
@Slf4j
@ProcessingGroup("transfers")
@Transactional
public class TransferProjection {

    private final TransferRepository repository;

    public TransferProjection(TransferRepository repository) {
        this.repository = repository;
    }

    @EventHandler
    public void on(TransferCreatedEvent e, @Timestamp Instant ts) {
        log.info("Projection <- TransferCreatedEvent {} ({} DH)", e.id(), e.montant());
        repository.save(Transfer.builder().id(e.id()).beneficiaryId(e.beneficiaryId()).ribSource(e.ribSource())
                .montant(e.montant()).description(e.description()).type(e.type()).status(e.status())
                .date(ts).updatedAt(ts).build());
    }

    @EventHandler
    public void on(TransferExecutedEvent e, @Timestamp Instant ts) {
        changeStatus(e.id(), TransferStatus.EXECUTED, ts, null);
    }

    @EventHandler
    public void on(TransferRejectedEvent e, @Timestamp Instant ts) {
        changeStatus(e.id(), TransferStatus.REJECTED, ts, e.reason());
    }

    @EventHandler
    public void on(TransferCanceledEvent e, @Timestamp Instant ts) {
        changeStatus(e.id(), TransferStatus.CANCELED, ts, null);
    }

    private void changeStatus(String id, TransferStatus status, Instant ts, String reason) {
        log.info("Projection <- {} -> {}", id, status);
        Transfer t = repository.findById(id).orElseThrow();
        t.setStatus(status);
        t.setUpdatedAt(ts);
        t.setRejectionReason(reason);
    }

    @ResetHandler
    public void reset() {
        repository.deleteAll();
    }

    @QueryHandler
    @Transactional(readOnly = true)
    public TransferList handle(GetAllTransfersQuery q) {
        String s = q.status() == null ? "" : q.status().trim().toUpperCase();
        List<Transfer> found = s.isEmpty() ? repository.findAllByOrderByDateDesc()
                : repository.findByStatusOrderByDateDesc(parse(s));
        return new TransferList(found.stream().map(TransferProjection::toDto).toList());
    }

    @QueryHandler
    @Transactional(readOnly = true)
    public TransferDTO handle(GetTransferByIdQuery q) {
        return repository.findById(q.id()).map(TransferProjection::toDto)
                .orElseThrow(() -> new IllegalArgumentException("Virement introuvable : " + q.id()));
    }

    @QueryHandler
    @Transactional(readOnly = true)
    public TransferList handle(GetTransfersByBeneficiaryQuery q) {
        return new TransferList(repository.findByBeneficiaryIdOrderByDateDesc(q.beneficiaryId()).stream()
                .map(TransferProjection::toDto).toList());
    }

    private static TransferStatus parse(String s) {
        try {
            return TransferStatus.valueOf(s);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Etat inconnu : " + s);
        }
    }

    private static TransferDTO toDto(Transfer t) {
        return new TransferDTO(t.getId(), t.getBeneficiaryId(), t.getRibSource(), t.getMontant(), t.getDescription(),
                String.valueOf(t.getDate()), t.getType(), t.getStatus(), String.valueOf(t.getUpdatedAt()), t.getRejectionReason());
    }
}
