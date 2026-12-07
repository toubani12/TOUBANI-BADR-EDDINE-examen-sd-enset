package toubani.badr.beneficiaryservice.command.aggregates;

import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.spring.stereotype.Aggregate;
import toubani.badr.commonapi.beneficiary.commands.CreateBeneficiaryCommand;
import toubani.badr.commonapi.beneficiary.commands.DeleteBeneficiaryCommand;
import toubani.badr.commonapi.beneficiary.commands.UpdateBeneficiaryCommand;
import toubani.badr.commonapi.beneficiary.events.BeneficiaryCreatedEvent;
import toubani.badr.commonapi.beneficiary.events.BeneficiaryDeletedEvent;
import toubani.badr.commonapi.beneficiary.events.BeneficiaryUpdatedEvent;
import toubani.badr.commonapi.enums.BeneficiaryType;
import toubani.badr.commonapi.exceptions.BusinessException;

import java.math.BigInteger;

/**
 * Write model of a beneficiary. Its state is rebuilt from the events stored in Axon Server.
 */
@Aggregate
public class BeneficiaryAggregate {

    @AggregateIdentifier
    private String id;
    private String nom;
    private String prenom;
    private String rib;
    private BeneficiaryType type;

    public BeneficiaryAggregate() {
        // required by Axon
    }

    @CommandHandler
    public BeneficiaryAggregate(CreateBeneficiaryCommand command) {
        String rib = normalizeRib(command.rib());
        checkBusinessRules(command.nom(), command.prenom(), rib, command.type());
        AggregateLifecycle.apply(new BeneficiaryCreatedEvent(
                command.id(), command.nom().trim(), command.prenom().trim(), rib, command.type()));
    }

    @CommandHandler
    public void handle(UpdateBeneficiaryCommand command) {
        String rib = normalizeRib(command.rib());
        checkBusinessRules(command.nom(), command.prenom(), rib, command.type());
        AggregateLifecycle.apply(new BeneficiaryUpdatedEvent(
                id, command.nom().trim(), command.prenom().trim(), rib, command.type()));
    }

    @CommandHandler
    public void handle(DeleteBeneficiaryCommand command) {
        AggregateLifecycle.apply(new BeneficiaryDeletedEvent(id));
    }

    @EventSourcingHandler
    public void on(BeneficiaryCreatedEvent event) {
        this.id = event.id();
        this.nom = event.nom();
        this.prenom = event.prenom();
        this.rib = event.rib();
        this.type = event.type();
    }

    @EventSourcingHandler
    public void on(BeneficiaryUpdatedEvent event) {
        this.nom = event.nom();
        this.prenom = event.prenom();
        this.rib = event.rib();
        this.type = event.type();
    }

    @EventSourcingHandler
    public void on(BeneficiaryDeletedEvent event) {
        AggregateLifecycle.markDeleted();
    }

    private void checkBusinessRules(String nom, String prenom, String rib, BeneficiaryType type) {
        if (nom == null || nom.isBlank()) {
            throw new BusinessException("Le nom du bénéficiaire est obligatoire");
        }
        if (prenom == null || prenom.isBlank()) {
            throw new BusinessException("Le prénom du bénéficiaire est obligatoire");
        }
        if (type == null) {
            throw new BusinessException("Le type de personne est obligatoire (PHYSIQUE ou MORALE)");
        }
        if (!isRibValid(rib)) {
            throw new BusinessException("RIB invalide : " + rib);
        }
    }

    private static String normalizeRib(String rib) {
        return rib == null ? null : rib.replaceAll("\\s", "");
    }

    /**
     * Simulates the call to the external REST service that validates a RIB.
     * Moroccan RIB: 24 digits = bank (3) + city (3) + account (16) + key (2),
     * the whole number must be a multiple of 97.
     */
    private boolean isRibValid(String rib) {
        if (rib == null || !rib.matches("\\d{24}")) {
            return false;
        }
        return new BigInteger(rib).mod(BigInteger.valueOf(97)).intValue() == 0;
    }
}
