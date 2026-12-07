package toubani.badr.commonapi.transfer.commands;

import org.axonframework.modelling.command.TargetAggregateIdentifier;
import toubani.badr.commonapi.enums.TransferType;

import java.math.BigDecimal;

public record CreateTransferCommand(
        @TargetAggregateIdentifier String id,
        String beneficiaryId,
        String ribSource,
        BigDecimal montant,
        String description,
        TransferType type) {
}
