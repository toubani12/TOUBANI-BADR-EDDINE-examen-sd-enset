package toubani.badr.commonapi.beneficiary.queries;

/**
 * @param keyword optional filter on nom / prenom / rib, empty string returns everything
 */
public record GetAllBeneficiariesQuery(String keyword) {
}
