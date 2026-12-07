package ma.enset.banking.chatbot.queries;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.modelcontextprotocol.spec.McpSchema.CallToolResult;
import ma.enset.banking.chatbot.client.BusinessReadClient;
import ma.enset.banking.chatbot.dto.ApiError;
import ma.enset.banking.chatbot.dto.ToolResponse;
import org.springaicommunity.mcp.annotation.McpTool;
import org.springaicommunity.mcp.annotation.McpTool.McpAnnotations;
import org.springaicommunity.mcp.annotation.McpToolParam;
import org.springframework.stereotype.Component;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

import java.net.SocketTimeoutException;
import java.util.function.Supplier;
import java.util.regex.Pattern;

@Component
public class BankingReadTools {

    private static final Pattern UUID_PATTERN = Pattern.compile(
            "[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}");

    private final BusinessReadClient client;
    private final ObjectMapper objectMapper;

    public BankingReadTools(BusinessReadClient client, ObjectMapper objectMapper) {
        this.client = client;
        this.objectMapper = objectMapper;
    }

    @McpTool(name = "list_beneficiaries", description = "Consulter tous les bénéficiaires enregistrés.",
            annotations = @McpAnnotations(readOnlyHint = true, destructiveHint = false,
                    idempotentHint = true, openWorldHint = false))
    public CallToolResult listBeneficiaries() {
        return read("beneficiary-service", client::listBeneficiaries);
    }

    @McpTool(name = "get_beneficiary", description = "Consulter un bénéficiaire par son identifiant UUID.",
            annotations = @McpAnnotations(readOnlyHint = true, destructiveHint = false,
                    idempotentHint = true, openWorldHint = false))
    public CallToolResult getBeneficiary(
            @McpToolParam(description = "Identifiant UUID du bénéficiaire", required = true) String id) {
        return readById("beneficiary-service", id, () -> client.getBeneficiary(id));
    }

    @McpTool(name = "list_transfers", description = "Consulter tous les virements et leurs états.",
            annotations = @McpAnnotations(readOnlyHint = true, destructiveHint = false,
                    idempotentHint = true, openWorldHint = false))
    public CallToolResult listTransfers() {
        return read("transfer-service", client::listTransfers);
    }

    @McpTool(name = "get_transfer", description = "Consulter un virement par son identifiant UUID.",
            annotations = @McpAnnotations(readOnlyHint = true, destructiveHint = false,
                    idempotentHint = true, openWorldHint = false))
    public CallToolResult getTransfer(
            @McpToolParam(description = "Identifiant UUID du virement", required = true) String id) {
        return readById("transfer-service", id, () -> client.getTransfer(id));
    }

    private CallToolResult readById(String service, String id, Supplier<?> query) {
        if (id == null || !UUID_PATTERN.matcher(id).matches()) {
            return error(service, "INVALID_ID", "Un identifiant UUID valide est obligatoire.");
        }
        return read(service, query);
    }

    private CallToolResult read(String service, Supplier<?> query) {
        try {
            Object data = query.get();
            if (data == null) {
                return error(service, "UPSTREAM_ERROR", "Réponse métier vide ou invalide.");
            }
            return result(new ToolResponse(true, service, data, null));
        } catch (RestClientResponseException exception) {
            if (exception.getStatusCode().value() == 404) {
                return error(service, "NOT_FOUND", "Ressource introuvable.");
            }
            return error(service, "UPSTREAM_ERROR", "Le service métier a refusé la consultation.");
        } catch (ResourceAccessException exception) {
            if (exception.getMostSpecificCause() instanceof SocketTimeoutException) {
                return error(service, "UPSTREAM_TIMEOUT", "Le service métier ne répond pas dans le délai imparti.");
            }
            return error(service, "SERVICE_UNAVAILABLE", "Le service métier est indisponible.");
        } catch (RestClientException exception) {
            return error(service, "UPSTREAM_ERROR", "Réponse métier illisible.");
        }
    }

    private CallToolResult error(String service, String code, String message) {
        return result(new ToolResponse(false, service, null, new ApiError(code, message)));
    }

    private CallToolResult result(ToolResponse response) {
        try {
            String json = objectMapper.writeValueAsString(response);
            return CallToolResult.builder()
                    .structuredContent(objectMapper.readTree(json))
                    .addTextContent(json)
                    .isError(!response.success())
                    .build();
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("Impossible de sérialiser la réponse MCP.", exception);
        }
    }
}
