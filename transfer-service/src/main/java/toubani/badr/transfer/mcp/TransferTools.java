package toubani.badr.transfer.mcp;

import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;
import toubani.badr.common.transfer.TransferQueries.*;

import java.util.List;

/**
 * Outils MCP exposes au chatbot, uniquement en lecture (Query Bus).
 */
@Component
public class TransferTools {

    private final QueryGateway queryGateway;

    public TransferTools(QueryGateway queryGateway) {
        this.queryGateway = queryGateway;
    }

    @Tool(name = "listTransfers",
            description = "Liste les virements du client du plus recent au plus ancien (montant en DH, type, etat). Filtre optionnel par etat : PENDING, EXECUTED, REJECTED ou CANCELED.")
    public List<TransferDTO> listTransfers(
            @ToolParam(description = "Etat du virement, chaine vide pour tous", required = false) String status) {
        return queryGateway.query(new GetAllTransfersQuery(status == null ? "" : status),
                ResponseTypes.instanceOf(TransferList.class)).join().items();
    }

    @Tool(name = "getTransfer", description = "Retourne le detail d'un virement a partir de son identifiant (ex : T-001).")
    public TransferDTO getTransfer(@ToolParam(description = "Identifiant du virement") String id) {
        return queryGateway.query(new GetTransferByIdQuery(id), ResponseTypes.instanceOf(TransferDTO.class)).join();
    }

    @Tool(name = "listTransfersByBeneficiary", description = "Liste les virements envoyes a un beneficiaire donne (identifiant B-xxx).")
    public List<TransferDTO> listTransfersByBeneficiary(@ToolParam(description = "Identifiant du beneficiaire") String beneficiaryId) {
        return queryGateway.query(new GetTransfersByBeneficiaryQuery(beneficiaryId),
                ResponseTypes.instanceOf(TransferList.class)).join().items();
    }
}
