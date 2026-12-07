package toubani.badr.transfer;

import org.junit.jupiter.api.Test;
import toubani.badr.common.transfer.TransferStatus;

import static org.assertj.core.api.Assertions.assertThat;

/** Matrice des transitions d'etat autorisees. */
class TransferStatusTest {

    @Test
    void pendingPeutPasserAuxTroisAutresEtats() {
        assertThat(TransferStatus.PENDING.allowedTransitions())
                .containsExactlyInAnyOrder(TransferStatus.EXECUTED, TransferStatus.REJECTED, TransferStatus.CANCELED);
    }

    @Test
    void lesEtatsFinauxNeBougentPlus() {
        for (TransferStatus s : new TransferStatus[]{TransferStatus.EXECUTED, TransferStatus.REJECTED, TransferStatus.CANCELED}) {
            assertThat(s.allowedTransitions()).isEmpty();
            for (TransferStatus target : TransferStatus.values()) {
                assertThat(s.canMoveTo(target)).isFalse();
            }
        }
    }
}
