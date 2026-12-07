package ma.enset.banking.transfer.config;

import ma.enset.banking.transfer.mcp.TransferMcpTools;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.tool.method.MethodToolCallbackProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Enregistrement des outils MCP du service virements.
 */
@Configuration
public class McpServerConfig {

    @Bean
    public ToolCallbackProvider transferToolCallbackProvider(TransferMcpTools transferMcpTools) {
        return MethodToolCallbackProvider.builder()
                .toolObjects(transferMcpTools)
                .build();
    }
}
