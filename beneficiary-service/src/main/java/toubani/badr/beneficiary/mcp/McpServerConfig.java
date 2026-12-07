package toubani.badr.beneficiary.mcp;

import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.tool.method.MethodToolCallbackProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Enregistre les methodes @Tool comme outils du serveur MCP (endpoint SSE /sse). */
@Configuration
public class McpServerConfig {

    @Bean
    ToolCallbackProvider beneficiaryToolCallbacks(BeneficiaryTools tools) {
        return MethodToolCallbackProvider.builder().toolObjects(tools).build();
    }
}
