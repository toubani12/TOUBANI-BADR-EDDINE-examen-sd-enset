package toubani.badr.beneficiaryservice;

import org.axonframework.test.aggregate.AggregateTestFixture;
import org.axonframework.test.aggregate.FixtureConfiguration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import toubani.badr.beneficiaryservice.command.aggregates.BeneficiaryAggregate;
import toubani.badr.commonapi.beneficiary.commands.CreateBeneficiaryCommand;
import toubani.badr.commonapi.beneficiary.commands.DeleteBeneficiaryCommand;
import toubani.badr.commonapi.beneficiary.commands.UpdateBeneficiaryCommand;
import toubani.badr.commonapi.beneficiary.events.BeneficiaryCreatedEvent;
import toubani.badr.commonapi.beneficiary.events.BeneficiaryDeletedEvent;
import toubani.badr.commonapi.beneficiary.events.BeneficiaryUpdatedEvent;
import toubani.badr.commonapi.enums.BeneficiaryType;
import toubani.badr.commonapi.exceptions.BusinessException;

class BeneficiaryAggregateTest {

    private static final String ID = "b-1";
    private static final String VALID_RIB = "007780000123456789012396";
    private static final String OTHER_VALID_RIB = "230780000456781234567883";

    private FixtureConfiguration<BeneficiaryAggregate> fixture;

    @BeforeEach
    void setUp() {
        fixture = new AggregateTestFixture<>(BeneficiaryAggregate.class);
    }

    @Test
    void createWithValidRibEmitsCreatedEvent() {
        fixture.givenNoPriorActivity()
                .when(new CreateBeneficiaryCommand(ID, "Toubani", "Badr", VALID_RIB, BeneficiaryType.PHYSIQUE))
                .expectSuccessfulHandlerExecution()
                .expectEvents(new BeneficiaryCreatedEvent(ID, "Toubani", "Badr", VALID_RIB, BeneficiaryType.PHYSIQUE));
    }

    @Test
    void ribWithSpacesIsNormalized() {
        fixture.givenNoPriorActivity()
                .when(new CreateBeneficiaryCommand(ID, "Wadouz", "SARL", "007 780 0001234567890123 96", BeneficiaryType.MORALE))
                .expectEvents(new BeneficiaryCreatedEvent(ID, "Wadouz", "SARL", VALID_RIB, BeneficiaryType.MORALE));
    }

    @Test
    void createWithWrongRibKeyIsRejected() {
        fixture.givenNoPriorActivity()
                .when(new CreateBeneficiaryCommand(ID, "Toubani", "Badr", "007780000123456789012397", BeneficiaryType.PHYSIQUE))
                .expectException(BusinessException.class)
                .expectNoEvents();
    }

    @Test
    void createWithWrongRibLengthIsRejected() {
        fixture.givenNoPriorActivity()
                .when(new CreateBeneficiaryCommand(ID, "Toubani", "Badr", "12345", BeneficiaryType.PHYSIQUE))
                .expectException(BusinessException.class)
                .expectNoEvents();
    }

    @Test
    void createWithoutNameIsRejected() {
        fixture.givenNoPriorActivity()
                .when(new CreateBeneficiaryCommand(ID, " ", "Badr", VALID_RIB, BeneficiaryType.PHYSIQUE))
                .expectException(BusinessException.class);
    }

    @Test
    void createWithoutTypeIsRejected() {
        fixture.givenNoPriorActivity()
                .when(new CreateBeneficiaryCommand(ID, "Toubani", "Badr", VALID_RIB, null))
                .expectException(BusinessException.class);
    }

    @Test
    void updateEmitsUpdatedEvent() {
        fixture.given(new BeneficiaryCreatedEvent(ID, "Toubani", "Badr", VALID_RIB, BeneficiaryType.PHYSIQUE))
                .when(new UpdateBeneficiaryCommand(ID, "Toubani", "Badr Eddine", OTHER_VALID_RIB, BeneficiaryType.PHYSIQUE))
                .expectEvents(new BeneficiaryUpdatedEvent(ID, "Toubani", "Badr Eddine", OTHER_VALID_RIB, BeneficiaryType.PHYSIQUE));
    }

    @Test
    void updateWithInvalidRibIsRejected() {
        fixture.given(new BeneficiaryCreatedEvent(ID, "Toubani", "Badr", VALID_RIB, BeneficiaryType.PHYSIQUE))
                .when(new UpdateBeneficiaryCommand(ID, "Toubani", "Badr", "000000000000000000000001", BeneficiaryType.PHYSIQUE))
                .expectException(BusinessException.class);
    }

    @Test
    void deleteEmitsDeletedEvent() {
        fixture.given(new BeneficiaryCreatedEvent(ID, "Toubani", "Badr", VALID_RIB, BeneficiaryType.PHYSIQUE))
                .when(new DeleteBeneficiaryCommand(ID))
                .expectEvents(new BeneficiaryDeletedEvent(ID))
                .expectMarkedDeleted();
    }
}
