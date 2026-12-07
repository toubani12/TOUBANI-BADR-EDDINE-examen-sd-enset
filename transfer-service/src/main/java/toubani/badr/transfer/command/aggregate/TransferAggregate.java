package toubani.badr.transfer.command.aggregate;

import lombok.NoArgsConstructor;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.spring.stereotype.Aggregate;
import toubani.badr.common.transfer.TransferCommands.CancelTransferCommand;
import toubani.badr.common.transfer.TransferCommands.CreateTransferCommand;
import toubani.badr.common.transfer.TransferCommands.ExecuteTransferCommand;
import toubani.badr.common.transfer.TransferCommands.RejectTransferCommand;
import toubani.badr.common.transfer.TransferEvents.TransferCanceledEvent;
import toubani.badr.common.transfer.TransferEvents.TransferCreatedEvent;
import toubani.badr.common.transfer.TransferEvents.TransferExecutedEvent;
import toubani.badr.common.transfer.TransferEvents.TransferRejectedEvent;
import toubani.badr.common.transfer.TransferStatus;
import toubani.badr.common.transfer.TransferType;

import java.math.BigDecimal;

import static org.axonframework.modelling.command.AggregateLifecycle.apply;

/**
 * Agregat Virement (partie Command), reconstruit depuis l'Event Store.
 * Transitions autorisees : PENDING -> EXECUTED | REJECTED | CANCELED. EXECUTED, REJECTED et CANCELED sont finaux.
 * Un virement INSTANTANE est execute des sa creation.
 */
@Aggregate
@NoArgsConstructor
public class TransferAggregate {

    static final BigDecimal MONTANT_MINIMUM = new BigDecimal("100");
    /** solde renvoye par le service de comptes simule */
    static final BigDecimal SOLDE_SIMULE = new BigDecimal("50000");

    @AggregateIdentifier
    private String id;
    private String ribSource;
    private BigDecimal montant;
    private TransferType type;
    private TransferStatus status;

    @CommandHandler
    public TransferAggregate(CreateTransferCommand cmd) {
        if (cmd.beneficiaryId() == null || cmd.beneficiaryId().isBlank())
            throw new IllegalArgumentException("Le beneficiaire est obligatoire");
        if (cmd.ribSource() == null || cmd.ribSource().isBlank())
            throw new IllegalArgumentException("Le RIB du compte debite est obligatoire");
        if (cmd.type() == null)
            throw new IllegalArgumentException("Le type de virement est obligatoire (NORMAL ou INSTANTANE)");
        if (cmd.montant() == null || cmd.montant().compareTo(MONTANT_MINIMUM) <= 0)
            throw new IllegalArgumentException("Le montant doit etre strictement superieur a 100 DH");
        if (!hasSufficientBalance(cmd.ribSource(), cmd.montant()))
            throw new IllegalArgumentException("Solde insuffisant sur le compte " + cmd.ribSource());

        apply(new TransferCreatedEvent(cmd.id(), cmd.beneficiaryId(), cmd.ribSource(), cmd.montant(),
                cmd.description(), cmd.type(), TransferStatus.PENDING));
        if (cmd.type() == TransferType.INSTANTANE) {
            apply(new TransferExecutedEvent(cmd.id()));
        }
    }

    @CommandHandler
    public void handle(ExecuteTransferCommand cmd) {
        checkTransition(TransferStatus.EXECUTED);
        apply(new TransferExecutedEvent(id));
    }

    @CommandHandler
    public void handle(RejectTransferCommand cmd) {
        checkTransition(TransferStatus.REJECTED);
        String reason = cmd.reason() == null || cmd.reason().isBlank() ? "Rejete par la banque" : cmd.reason();
        apply(new TransferRejectedEvent(id, reason));
    }

    @CommandHandler
    public void handle(CancelTransferCommand cmd) {
        checkTransition(TransferStatus.CANCELED);
        apply(new TransferCanceledEvent(id));
    }

    @EventSourcingHandler
    public void on(TransferCreatedEvent e) {
        this.id = e.id();
        this.ribSource = e.ribSource();
        this.montant = e.montant();
        this.type = e.type();
        this.status = e.status();
    }

    @EventSourcingHandler
    public void on(TransferExecutedEvent e) {
        this.status = TransferStatus.EXECUTED;
    }

    @EventSourcingHandler
    public void on(TransferRejectedEvent e) {
        this.status = TransferStatus.REJECTED;
    }

    @EventSourcingHandler
    public void on(TransferCanceledEvent e) {
        this.status = TransferStatus.CANCELED;
    }

    private void checkTransition(TransferStatus target) {
        if (!status.canMoveTo(target)) {
            throw new IllegalStateException("Transition interdite : " + status + " -> " + target);
        }
    }

    /** Simule l'appel au service des comptes qui renvoie le solde du compte debite. */
    private boolean hasSufficientBalance(String rib, BigDecimal amount) {
        BigDecimal solde = SOLDE_SIMULE;
        return solde.compareTo(amount) >= 0;
    }
}
