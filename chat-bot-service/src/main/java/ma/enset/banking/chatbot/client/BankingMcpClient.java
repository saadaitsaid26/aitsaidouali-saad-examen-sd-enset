package ma.enset.banking.chatbot.client;

import io.modelcontextprotocol.client.McpClient;
import io.modelcontextprotocol.client.McpSyncClient;
import io.modelcontextprotocol.client.transport.HttpClientStreamableHttpTransport;
import io.modelcontextprotocol.spec.McpSchema.Implementation;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.Duration;

@Component
public class BankingMcpClient {

    private final String serverUrl;

    public BankingMcpClient(@Value("${chatbot.mcp.server-url}") String serverUrl) {
        this.serverUrl = serverUrl;
    }

    public McpSyncClient connect() {
        var transport = HttpClientStreamableHttpTransport.builder(serverUrl)
                .endpoint("/mcp")
                .connectTimeout(Duration.ofSeconds(2))
                .build();
        var client = McpClient.sync(transport)
                .clientInfo(new Implementation("banking-assistant", "1.0.0"))
                .requestTimeout(Duration.ofSeconds(15))
                .build();
        try {
            client.initialize();
            return client;
        } catch (RuntimeException exception) {
            client.close();
            throw exception;
        }
    }
}
