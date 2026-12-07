package toubani.badr.beneficiary.mcp;

import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;
import toubani.badr.common.beneficiary.BeneficiaryQueries.BeneficiaryDTO;
import toubani.badr.common.beneficiary.BeneficiaryQueries.BeneficiaryList;
import toubani.badr.common.beneficiary.BeneficiaryQueries.GetAllBeneficiariesQuery;
import toubani.badr.common.beneficiary.BeneficiaryQueries.GetBeneficiaryByIdQuery;

import java.util.List;

/**
 * Outils MCP exposes au chatbot. Ils n'utilisent que la partie lecture (Query Bus) : l'assistant ne peut rien modifier.
 */
@Component
public class BeneficiaryTools {

    private final QueryGateway queryGateway;

    public BeneficiaryTools(QueryGateway queryGateway) {
        this.queryGateway = queryGateway;
    }

    @Tool(name = "listBeneficiaries",
            description = "Liste les beneficiaires du client (id, nom, prenom, RIB, type PHYSIQUE ou MORALE). Filtre optionnel sur le nom, le prenom ou le RIB.")
    public List<BeneficiaryDTO> listBeneficiaries(
            @ToolParam(description = "Mot cle de recherche, chaine vide pour tout lister", required = false) String keyword) {
        return queryGateway.query(new GetAllBeneficiariesQuery(keyword == null ? "" : keyword),
                ResponseTypes.instanceOf(BeneficiaryList.class)).join().items();
    }

    @Tool(name = "getBeneficiary", description = "Retourne le detail d'un beneficiaire a partir de son identifiant (ex : B-001).")
    public BeneficiaryDTO getBeneficiary(@ToolParam(description = "Identifiant du beneficiaire") String id) {
        return queryGateway.query(new GetBeneficiaryByIdQuery(id), ResponseTypes.instanceOf(BeneficiaryDTO.class)).join();
    }
}
