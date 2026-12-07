package toubani.badr.commonapi.transfer.events;

import toubani.badr.commonapi.enums.TransferStatus;
import toubani.badr.commonapi.enums.TransferType;

import java.math.BigDecimal;

/**
 * @param date ISO-8601 instant, kept as a String to stay serializer agnostic
 */
public record TransferCreatedEvent(
        String id,
        String beneficiaryId,
        String ribSource,
        BigDecimal montant,
        String description,
        String date,
        TransferType type,
        TransferStatus status) {
}
