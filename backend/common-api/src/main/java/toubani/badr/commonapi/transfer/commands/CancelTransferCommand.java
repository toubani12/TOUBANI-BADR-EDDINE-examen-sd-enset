package toubani.badr.commonapi.transfer.commands;

import org.axonframework.modelling.command.TargetAggregateIdentifier;

public record CancelTransferCommand(@TargetAggregateIdentifier String id) {
}
