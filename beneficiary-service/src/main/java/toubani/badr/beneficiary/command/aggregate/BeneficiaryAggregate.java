package toubani.badr.beneficiary.command.aggregate;

import lombok.NoArgsConstructor;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.spring.stereotype.Aggregate;
import toubani.badr.common.beneficiary.BeneficiaryCommands.CreateBeneficiaryCommand;
import toubani.badr.common.beneficiary.BeneficiaryCommands.DeleteBeneficiaryCommand;
import toubani.badr.common.beneficiary.BeneficiaryCommands.UpdateBeneficiaryCommand;
import toubani.badr.common.beneficiary.BeneficiaryEvents.BeneficiaryCreatedEvent;
import toubani.badr.common.beneficiary.BeneficiaryEvents.BeneficiaryDeletedEvent;
import toubani.badr.common.beneficiary.BeneficiaryEvents.BeneficiaryUpdatedEvent;
import toubani.badr.common.beneficiary.PersonType;

import java.math.BigInteger;

import static org.axonframework.modelling.command.AggregateLifecycle.apply;

/**
 * Agregat Beneficiaire (partie Command). Son etat n'est jamais stocke tel quel :
 * il est reconstruit a partir des evenements lus dans Axon Server (Event Sourcing).
 */
@Aggregate
@NoArgsConstructor
public class BeneficiaryAggregate {

    private static final BigInteger NINETY_SEVEN = BigInteger.valueOf(97);

    @AggregateIdentifier
    private String id;
    private String nom;
    private String prenom;
    private String rib;
    private PersonType type;

    @CommandHandler
    public BeneficiaryAggregate(CreateBeneficiaryCommand cmd) {
        String rib = normalize(cmd.rib());
        validate(cmd.nom(), cmd.prenom(), rib, cmd.type());
        apply(new BeneficiaryCreatedEvent(cmd.id(), cmd.nom().trim(), cmd.prenom().trim(), rib, cmd.type()));
    }

    @CommandHandler
    public void handle(UpdateBeneficiaryCommand cmd) {
        String rib = normalize(cmd.rib());
        validate(cmd.nom(), cmd.prenom(), rib, cmd.type());
        if (cmd.nom().trim().equals(nom) && cmd.prenom().trim().equals(prenom) && rib.equals(this.rib) && cmd.type() == type) {
            throw new IllegalStateException("Aucune modification pour le beneficiaire " + id);
        }
        apply(new BeneficiaryUpdatedEvent(id, cmd.nom().trim(), cmd.prenom().trim(), rib, cmd.type()));
    }

    @CommandHandler
    public void handle(DeleteBeneficiaryCommand cmd) {
        apply(new BeneficiaryDeletedEvent(id));
    }

    @EventSourcingHandler
    public void on(BeneficiaryCreatedEvent e) {
        this.id = e.id();
        this.nom = e.nom();
        this.prenom = e.prenom();
        this.rib = e.rib();
        this.type = e.type();
    }

    @EventSourcingHandler
    public void on(BeneficiaryUpdatedEvent e) {
        this.nom = e.nom();
        this.prenom = e.prenom();
        this.rib = e.rib();
        this.type = e.type();
    }

    @EventSourcingHandler
    public void on(BeneficiaryDeletedEvent e) {
        AggregateLifecycle.markDeleted();
    }

    private void validate(String nom, String prenom, String rib, PersonType type) {
        if (nom == null || nom.isBlank()) throw new IllegalArgumentException("Le nom du beneficiaire est obligatoire");
        if (prenom == null || prenom.isBlank()) throw new IllegalArgumentException("Le prenom du beneficiaire est obligatoire");
        if (type == null) throw new IllegalArgumentException("Le type de personne est obligatoire (PHYSIQUE ou MORALE)");
        if (!isRibValid(rib)) throw new IllegalArgumentException("RIB invalide : " + rib);
    }

    private static String normalize(String rib) {
        return rib == null ? "" : rib.replaceAll("\\s", "");
    }

    /**
     * Simule l'appel au service REST de validation des RIB.
     * RIB marocain : 24 chiffres = banque (3) + ville (3) + compte (16) + cle (2) ; le nombre complet est un multiple de 97.
     */
    private boolean isRibValid(String rib) {
        return rib.matches("\\d{24}") && new BigInteger(rib).mod(NINETY_SEVEN).signum() == 0;
    }
}
