package toubani.badr.common.beneficiary;

import java.util.List;

/** Requetes traitees par la partie Query de Beneficiary-Service. */
public final class BeneficiaryQueries {
    private BeneficiaryQueries() {}

    /** keyword vide = tous les beneficiaires, sinon filtre sur nom, prenom ou RIB. */
    public record GetAllBeneficiariesQuery(String keyword) {}

    public record GetBeneficiaryByIdQuery(String id) {}

    /**
     * Enveloppe des reponses multiples : un champ type List<BeneficiaryDTO> garde l'information generique
     * lors de la serialisation Jackson a travers Axon Server (une List brute arrive en LinkedHashMap).
     */
    public record BeneficiaryList(List<BeneficiaryDTO> items) {}

    public record BeneficiaryDTO(String id, String nom, String prenom, String rib, PersonType type,
                                 String createdAt, String updatedAt) {}
}
