package toubani.badr.commonapi.beneficiary.commands;

import org.axonframework.modelling.command.TargetAggregateIdentifier;

public record DeleteBeneficiaryCommand(@TargetAggregateIdentifier String id) {
}
