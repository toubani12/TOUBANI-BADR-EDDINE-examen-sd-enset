package toubani.badr.common.transfer;

import java.math.BigDecimal;
import java.util.List;

/** Requetes traitees par la partie Query de Transfer-Service. */
public final class TransferQueries {
    private TransferQueries() {}

    /** status vide = tous les virements, sinon PENDING, EXECUTED, REJECTED ou CANCELED. */
    public record GetAllTransfersQuery(String status) {}

    public record GetTransferByIdQuery(String id) {}

    public record GetTransfersByBeneficiaryQuery(String beneficiaryId) {}

    /** Enveloppe des reponses multiples (voir BeneficiaryQueries.BeneficiaryList). */
    public record TransferList(List<TransferDTO> items) {}

    public record TransferDTO(String id, String beneficiaryId, String ribSource, BigDecimal montant,
                              String description, String date, TransferType type, TransferStatus status,
                              String updatedAt, String rejectionReason) {}
}
