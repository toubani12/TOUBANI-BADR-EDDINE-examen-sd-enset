package toubani.badr.beneficiaryservice.command.dtos;

import toubani.badr.commonapi.enums.BeneficiaryType;

public record BeneficiaryRequestDTO(String nom, String prenom, String rib, BeneficiaryType type) {
}
