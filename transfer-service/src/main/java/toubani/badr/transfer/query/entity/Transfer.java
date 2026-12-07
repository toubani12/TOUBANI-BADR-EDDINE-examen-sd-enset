package toubani.badr.transfer.query.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import lombok.*;
import toubani.badr.common.transfer.TransferStatus;
import toubani.badr.common.transfer.TransferType;

import java.math.BigDecimal;
import java.time.Instant;

/** Modele de lecture d'un virement, alimente par les evenements. */
@Entity
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Transfer {
    @Id
    private String id;
    private String beneficiaryId;
    private String ribSource;
    private BigDecimal montant;
    private String description;
    private Instant date;
    @Enumerated(EnumType.STRING)
    private TransferType type;
    @Enumerated(EnumType.STRING)
    private TransferStatus status;
    private Instant updatedAt;
    private String rejectionReason;
}
