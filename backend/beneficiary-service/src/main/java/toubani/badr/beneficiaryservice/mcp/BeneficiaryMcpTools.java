package toubani.badr.beneficiaryservice.mcp;

import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;
import toubani.badr.beneficiaryservice.query.dtos.BeneficiaryDTO;
import toubani.badr.beneficiaryservice.query.dtos.BeneficiaryList;
import toubani.badr.commonapi.beneficiary.queries.GetAllBeneficiariesQuery;
import toubani.badr.commonapi.beneficiary.queries.GetBeneficiaryByIdQuery;

import java.util.List;

/**
 * Read-only tools exposed to the chatbot through MCP. They only use the query side (CQRS).
 */
@Component
public class BeneficiaryMcpTools {

    private final QueryGateway queryGateway;

    public BeneficiaryMcpTools(QueryGateway queryGateway) {
        this.queryGateway = queryGateway;
    }

    @Tool(name = "listBeneficiaries",
            description = "Liste les bénéficiaires du client. Filtre optionnel sur le nom, le prénom ou le RIB.")
    public List<BeneficiaryDTO> listBeneficiaries(
            @ToolParam(description = "Mot clé de recherche, chaîne vide pour tout lister", required = false) String keyword) {
        return queryGateway.query(new GetAllBeneficiariesQuery(keyword == null ? "" : keyword),
                ResponseTypes.instanceOf(BeneficiaryList.class)).join().items();
    }

    @Tool(name = "getBeneficiary", description = "Retourne le détail d'un bénéficiaire à partir de son identifiant.")
    public BeneficiaryDTO getBeneficiary(@ToolParam(description = "Identifiant du bénéficiaire") String id) {
        return queryGateway.query(new GetBeneficiaryByIdQuery(id),
                ResponseTypes.instanceOf(BeneficiaryDTO.class)).join();
    }
}
