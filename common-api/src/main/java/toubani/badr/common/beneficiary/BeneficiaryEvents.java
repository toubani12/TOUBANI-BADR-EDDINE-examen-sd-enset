package toubani.badr.common.beneficiary;

/** Evenements metier publies dans l'Event Store (Axon Server). */
public final class BeneficiaryEvents {
    private BeneficiaryEvents() {}

    public record BeneficiaryCreatedEvent(String id, String nom, String prenom, String rib, PersonType type) {}

    public record BeneficiaryUpdatedEvent(String id, String nom, String prenom, String rib, PersonType type) {}

    public record BeneficiaryDeletedEvent(String id) {}
}
