package toubani.badr.commonapi.enums;

import java.util.EnumSet;
import java.util.Set;

/**
 * Transfer life cycle. PENDING is the only state that can move,
 * EXECUTED, REJECTED and CANCELED are final.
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
