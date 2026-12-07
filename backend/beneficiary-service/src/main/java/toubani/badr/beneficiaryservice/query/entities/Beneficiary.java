package toubani.badr.beneficiaryservice.query.entities;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import toubani.badr.commonapi.enums.BeneficiaryType;

/**
 * Read model of a beneficiary, fed by the projection.
 */
@Entity
public class Beneficiary {

    @Id
    private String id;
    private String nom;
    private String prenom;
    private String rib;
    @Enumerated(EnumType.STRING)
    private BeneficiaryType type;

    public Beneficiary() {
    }

    public Beneficiary(String id, String nom, String prenom, String rib, BeneficiaryType type) {
        this.id = id;
        this.nom = nom;
        this.prenom = prenom;
        this.rib = rib;
        this.type = type;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    public String getPrenom() { return prenom; }
    public void setPrenom(String prenom) { this.prenom = prenom; }
    public String getRib() { return rib; }
    public void setRib(String rib) { this.rib = rib; }
    public BeneficiaryType getType() { return type; }
    public void setType(BeneficiaryType type) { this.type = type; }
}
