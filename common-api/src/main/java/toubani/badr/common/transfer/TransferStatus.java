package toubani.badr.common.transfer;

import java.util.EnumSet;
import java.util.Set;

/**
 * Cycle de vie d'un virement.
 * PENDING -> EXECUTED | REJECTED | CANCELED ; les trois autres etats sont finaux.
 */
public enum TransferStatus {
    PENDING,
    EXECUTED,
    REJECTED,
    CANCELED;

    public Set<TransferStatus> allowedTransitions() {
        return switch (this) {
            case PENDING -> EnumSet.of(EXECUTED, REJECTED, CANCELED);
            case EXECUTED, REJECTED, CANCELED -> EnumSet.noneOf(TransferStatus.class);
        };
    }

    public boolean canMoveTo(TransferStatus target) {
        return allowedTransitions().contains(target);
    }
}
