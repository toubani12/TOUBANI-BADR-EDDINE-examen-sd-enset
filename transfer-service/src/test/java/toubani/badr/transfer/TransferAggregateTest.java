package toubani.badr.transfer;

import org.axonframework.test.aggregate.AggregateTestFixture;
import org.axonframework.test.aggregate.FixtureConfiguration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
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
import toubani.badr.transfer.command.aggregate.TransferAggregate;

import java.math.BigDecimal;

/** Regles de creation et transitions d'etat de l'agregat Virement. */
class TransferAggregateTest {

    private static final String ID = "T-100";
    private static final String BENEFICIARY = "B-001";
    private static final String RIB = "007180000111222333444594";

    private FixtureConfiguration<TransferAggregate> fixture;

    @BeforeEach
    void setUp() {
        fixture = new AggregateTestFixture<>(TransferAggregate.class);
    }

    private static CreateTransferCommand create(String montant, TransferType type) {
        return new CreateTransferCommand(ID, BENEFICIARY, RIB, new BigDecimal(montant), "Loyer", type);
    }

    private static TransferCreatedEvent created(String montant, TransferType type) {
        return new TransferCreatedEvent(ID, BENEFICIARY, RIB, new BigDecimal(montant), "Loyer", type, TransferStatus.PENDING);
    }

    // ------------------------------------------------------------ regles de creation

    @Test
    void virementNormalCreeEnAttente() {
        fixture.givenNoPriorActivity()
                .when(create("500", TransferType.NORMAL))
                .expectSuccessfulHandlerExecution()
                .expectEvents(created("500", TransferType.NORMAL));
    }

    @Test
    void virementInstantaneExecuteImmediatement() {
        fixture.givenNoPriorActivity()
                .when(create("1500", TransferType.INSTANTANE))
                .expectEvents(created("1500", TransferType.INSTANTANE), new TransferExecutedEvent(ID));
    }

    @Test
    void montantEgalA100Refuse() {
        fixture.givenNoPriorActivity()
                .when(create("100", TransferType.NORMAL))
                .expectException(IllegalArgumentException.class)
                .expectExceptionMessage("Le montant doit etre strictement superieur a 100 DH")
                .expectNoEvents();
    }

    @Test
    void montantJusteAuDessusDe100Accepte() {
        fixture.givenNoPriorActivity()
                .when(create("100.01", TransferType.NORMAL))
                .expectEvents(created("100.01", TransferType.NORMAL));
    }

    @Test
    void montantInferieurA100Refuse() {
        fixture.givenNoPriorActivity()
                .when(create("50", TransferType.NORMAL))
                .expectException(IllegalArgumentException.class)
                .expectNoEvents();
    }

    @Test
    void soldeInsuffisantRefuse() {
        fixture.givenNoPriorActivity()
                .when(create("60000", TransferType.NORMAL))
                .expectException(IllegalArgumentException.class)
                .expectExceptionMessage("Solde insuffisant sur le compte " + RIB)
                .expectNoEvents();
    }

    @Test
    void typeObligatoire() {
        fixture.givenNoPriorActivity()
                .when(new CreateTransferCommand(ID, BENEFICIARY, RIB, new BigDecimal("500"), "Loyer", null))
                .expectException(IllegalArgumentException.class);
    }

    // ------------------------------------------------------------ transitions autorisees

    @Test
    void pendingVersExecuted() {
        fixture.given(created("500", TransferType.NORMAL))
                .when(new ExecuteTransferCommand(ID))
                .expectEvents(new TransferExecutedEvent(ID));
    }

    @Test
    void pendingVersRejected() {
        fixture.given(created("500", TransferType.NORMAL))
                .when(new RejectTransferCommand(ID, "Compte beneficiaire cloture"))
                .expectEvents(new TransferRejectedEvent(ID, "Compte beneficiaire cloture"));
    }

    @Test
    void pendingVersCanceled() {
        fixture.given(created("500", TransferType.NORMAL))
                .when(new CancelTransferCommand(ID))
                .expectEvents(new TransferCanceledEvent(ID));
    }

    // ------------------------------------------------------------ transitions interdites (etats finaux)

    @Test
    void executedNePeutPasEtreAnnule() {
        fixture.given(created("500", TransferType.NORMAL), new TransferExecutedEvent(ID))
                .when(new CancelTransferCommand(ID))
                .expectException(IllegalStateException.class)
                .expectExceptionMessage("Transition interdite : EXECUTED -> CANCELED")
                .expectNoEvents();
    }

    @Test
    void executedNePeutPasEtreReexecute() {
        fixture.given(created("500", TransferType.NORMAL), new TransferExecutedEvent(ID))
                .when(new ExecuteTransferCommand(ID))
                .expectException(IllegalStateException.class);
    }

    @Test
    void rejectedNePeutPasEtreExecute() {
        fixture.given(created("500", TransferType.NORMAL), new TransferRejectedEvent(ID, "KO"))
                .when(new ExecuteTransferCommand(ID))
                .expectException(IllegalStateException.class)
                .expectNoEvents();
    }

    @Test
    void canceledNePeutPasEtreRejete() {
        fixture.given(created("500", TransferType.NORMAL), new TransferCanceledEvent(ID))
                .when(new RejectTransferCommand(ID, "KO"))
                .expectException(IllegalStateException.class)
                .expectNoEvents();
    }

    @Test
    void instantaneNePeutPasEtreAnnule() {
        fixture.given(created("1500", TransferType.INSTANTANE), new TransferExecutedEvent(ID))
                .when(new CancelTransferCommand(ID))
                .expectException(IllegalStateException.class);
    }
}
