package toubani.badr.commonapi.beneficiary.commands;

import org.axonframework.modelling.command.TargetAggregateIdentifier;
import toubani.badr.commonapi.enums.BeneficiaryType;

public record CreateBeneficiaryCommand(
        @TargetAggregateIdentifier String id,
        String nom,
        String prenom,
        String rib,
        BeneficiaryType type) {
}
