package ma.enset.banking.beneficiary.config;

import ma.enset.banking.beneficiary.mcp.BeneficiaryMcpTools;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.tool.method.MethodToolCallbackProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Enregistre les outils MCP du service beneficiaires aupres du serveur MCP Spring AI.
 * Le serveur est expose en HTTP+SSE (endpoint /sse) par le starter spring-ai-mcp-server-webmvc.
 */
@Configuration
public class McpServerConfig {

    @Bean
    public ToolCallbackProvider beneficiaryToolCallbackProvider(BeneficiaryMcpTools beneficiaryMcpTools) {
        return MethodToolCallbackProvider.builder()
                .toolObjects(beneficiaryMcpTools)
                .build();
    }
}
