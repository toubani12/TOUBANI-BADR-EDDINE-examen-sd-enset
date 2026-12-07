package toubani.badr.beneficiary.query.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import lombok.*;
import toubani.badr.common.beneficiary.PersonType;

import java.time.Instant;

/** Modele de lecture (partie Query) stocke en base, alimente par les evenements. */
@Entity
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Beneficiary {
    @Id
    private String id;
    private String nom;
    private String prenom;
    private String rib;
    @Enumerated(EnumType.STRING)
    private PersonType type;
    private Instant createdAt;
    private Instant updatedAt;
}
