package toubani.badr.beneficiaryservice.query.dtos;

import java.util.List;

/**
 * Wrapper used as query response: with the Jackson serializer a bare List loses its element type.
 */
public record BeneficiaryList(List<BeneficiaryDTO> items) {
}
