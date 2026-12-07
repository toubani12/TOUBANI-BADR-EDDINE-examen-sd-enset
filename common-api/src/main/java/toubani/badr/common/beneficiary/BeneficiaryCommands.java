package toubani.badr.common.beneficiary;

import org.axonframework.modelling.command.TargetAggregateIdentifier;

/** Commandes du micro-service Beneficiary-Service (partie Command). */
public final class BeneficiaryCommands {
    private BeneficiaryCommands() {}

    public record CreateBeneficiaryCommand(@TargetAggregateIdentifier String id, String nom, String prenom,
                                           String rib, PersonType type) {}

    public record UpdateBeneficiaryCommand(@TargetAggregateIdentifier String id, String nom, String prenom,
                                           String rib, PersonType type) {}

    public record DeleteBeneficiaryCommand(@TargetAggregateIdentifier String id) {}
}
