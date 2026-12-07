package toubani.badr.commonapi.beneficiary.events;

import toubani.badr.commonapi.enums.BeneficiaryType;

public record BeneficiaryUpdatedEvent(String id, String nom, String prenom, String rib, BeneficiaryType type) {
}
