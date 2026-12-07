package toubani.badr.beneficiary;

import org.axonframework.test.aggregate.AggregateTestFixture;
import org.axonframework.test.aggregate.FixtureConfiguration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import toubani.badr.beneficiary.command.aggregate.BeneficiaryAggregate;
import toubani.badr.common.beneficiary.BeneficiaryCommands.CreateBeneficiaryCommand;
import toubani.badr.common.beneficiary.BeneficiaryCommands.DeleteBeneficiaryCommand;
import toubani.badr.common.beneficiary.BeneficiaryCommands.UpdateBeneficiaryCommand;
import toubani.badr.common.beneficiary.BeneficiaryEvents.BeneficiaryCreatedEvent;
import toubani.badr.common.beneficiary.BeneficiaryEvents.BeneficiaryDeletedEvent;
import toubani.badr.common.beneficiary.BeneficiaryEvents.BeneficiaryUpdatedEvent;
import toubani.badr.common.beneficiary.PersonType;

/** Tests des regles metier de l'agregat : given (evenements passes) / when (commande) / then (evenements attendus). */
class BeneficiaryAggregateTest {

    private static final String ID = "B-100";
    private static final String VALID_RIB = "007780000123456789012396";
    private static final String OTHER_VALID_RIB = "230780000456781234567883";

    private FixtureConfiguration<BeneficiaryAggregate> fixture;

    @BeforeEach
    void setUp() {
        fixture = new AggregateTestFixture<>(BeneficiaryAggregate.class);
    }

    @Test
    void creationAvecRibValide() {
        fixture.givenNoPriorActivity()
                .when(new CreateBeneficiaryCommand(ID, "Toubani", "Badr", VALID_RIB, PersonType.PHYSIQUE))
                .expectSuccessfulHandlerExecution()
                .expectEvents(new BeneficiaryCreatedEvent(ID, "Toubani", "Badr", VALID_RIB, PersonType.PHYSIQUE));
    }

    @Test
    void ribAvecEspacesEstNormalise() {
        fixture.givenNoPriorActivity()
                .when(new CreateBeneficiaryCommand(ID, "Wadouz", "SARL AU", "007 780 0001234567890123 96", PersonType.MORALE))
                .expectEvents(new BeneficiaryCreatedEvent(ID, "Wadouz", "SARL AU", VALID_RIB, PersonType.MORALE));
    }

    @Test
    void creationRefuseeSiCleRibFausse() {
        fixture.givenNoPriorActivity()
                .when(new CreateBeneficiaryCommand(ID, "Toubani", "Badr", "007780000123456789012397", PersonType.PHYSIQUE))
                .expectException(IllegalArgumentException.class)
                .expectExceptionMessage("RIB invalide : 007780000123456789012397")
                .expectNoEvents();
    }

    @Test
    void creationRefuseeSiRibTropCourt() {
        fixture.givenNoPriorActivity()
                .when(new CreateBeneficiaryCommand(ID, "Toubani", "Badr", "12345", PersonType.PHYSIQUE))
                .expectException(IllegalArgumentException.class)
                .expectNoEvents();
    }

    @Test
    void creationRefuseeSansNom() {
        fixture.givenNoPriorActivity()
                .when(new CreateBeneficiaryCommand(ID, " ", "Badr", VALID_RIB, PersonType.PHYSIQUE))
                .expectException(IllegalArgumentException.class);
    }

    @Test
    void creationRefuseeSansType() {
        fixture.givenNoPriorActivity()
                .when(new CreateBeneficiaryCommand(ID, "Toubani", "Badr", VALID_RIB, null))
                .expectException(IllegalArgumentException.class);
    }

    @Test
    void modification() {
        fixture.given(new BeneficiaryCreatedEvent(ID, "Toubani", "Badr", VALID_RIB, PersonType.PHYSIQUE))
                .when(new UpdateBeneficiaryCommand(ID, "Toubani", "Badr Eddine", OTHER_VALID_RIB, PersonType.PHYSIQUE))
                .expectEvents(new BeneficiaryUpdatedEvent(ID, "Toubani", "Badr Eddine", OTHER_VALID_RIB, PersonType.PHYSIQUE));
    }

    @Test
    void modificationSansChangementRefusee() {
        fixture.given(new BeneficiaryCreatedEvent(ID, "Toubani", "Badr", VALID_RIB, PersonType.PHYSIQUE))
                .when(new UpdateBeneficiaryCommand(ID, "Toubani", "Badr", VALID_RIB, PersonType.PHYSIQUE))
                .expectException(IllegalStateException.class);
    }

    @Test
    void modificationAvecRibInvalideRefusee() {
        fixture.given(new BeneficiaryCreatedEvent(ID, "Toubani", "Badr", VALID_RIB, PersonType.PHYSIQUE))
                .when(new UpdateBeneficiaryCommand(ID, "Toubani", "Badr", "000000000000000000000001", PersonType.PHYSIQUE))
                .expectException(IllegalArgumentException.class);
    }

    @Test
    void suppression() {
        fixture.given(new BeneficiaryCreatedEvent(ID, "Toubani", "Badr", VALID_RIB, PersonType.PHYSIQUE))
                .when(new DeleteBeneficiaryCommand(ID))
                .expectEvents(new BeneficiaryDeletedEvent(ID))
                .expectMarkedDeleted();
    }
}
