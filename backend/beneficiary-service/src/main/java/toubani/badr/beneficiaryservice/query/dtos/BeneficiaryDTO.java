package toubani.badr.beneficiaryservice.query.dtos;

import toubani.badr.beneficiaryservice.query.entities.Beneficiary;
import toubani.badr.commonapi.enums.BeneficiaryType;

public record BeneficiaryDTO(String id, String nom, String prenom, String rib, BeneficiaryType type) {
    public static BeneficiaryDTO from(Beneficiary b) {
        return new BeneficiaryDTO(b.getId(), b.getNom(), b.getPrenom(), b.getRib(), b.getType());
    }
}
