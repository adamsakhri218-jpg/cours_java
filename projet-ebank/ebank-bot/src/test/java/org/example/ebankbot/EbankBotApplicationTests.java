package org.example.ebankbot;

import org.junit.jupiter.api.Test;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;

// Le test demarre sans les serveurs MCP ni Eureka
@SpringBootTest(properties = {
        "spring.ai.mcp.client.enabled=false",
        "eureka.client.enabled=false"
})
class EbankBotApplicationTests {

    @TestConfiguration
    static class SansServeurMcp {
        @Bean
        ToolCallbackProvider tools() {
            return ToolCallbackProvider.from();
        }
    }

    @Test
    void contextLoads() {
    }

}
