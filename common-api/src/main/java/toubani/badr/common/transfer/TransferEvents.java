package toubani.badr.common.transfer;

import java.math.BigDecimal;

/**
 * Evenements metier publies dans l'Event Store (Axon Server).
 * La date d'un evenement est son horodatage Axon (@Timestamp), elle n'est donc pas dupliquee dans le payload.
 */
public final class TransferEvents {
    private TransferEvents() {}

    public record TransferCreatedEvent(String id, String beneficiaryId, String ribSource, BigDecimal montant,
                                       String description, TransferType type, TransferStatus status) {}

    public record TransferExecutedEvent(String id) {}

    public record TransferRejectedEvent(String id, String reason) {}

    public record TransferCanceledEvent(String id) {}
}
