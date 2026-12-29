package org.example.ai.chat;

import org.example.ai.tool.CustomerTools;
import org.example.ai.tool.SupportTools;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

@Service
public class CustomerSupportAgent {

    private final ChatClient chatClient;
    private final CustomerTools customerTools;
    private final SupportTools supportTools;
    private final AgentResultValidator validator;

    public CustomerSupportAgent(
            ChatClient.Builder builder,
            CustomerTools customerTools,
            SupportTools supportTools,
            AgentResultValidator validator) {

        this.chatClient = builder
                .defaultSystem(AgentInstructions.CUSTOMER_SUPPORT)
                .build();

        this.customerTools = customerTools;
        this.supportTools = supportTools;
        this.validator = validator;
    }

    public AgentExecutionResponse execute(
            String userMessage) {

        String executionId =
                java.util.UUID.randomUUID().toString();

        java.time.Instant startedAt =
                java.time.Instant.now();

        long start = System.nanoTime();

        try (var ignored =
                     org.slf4j.MDC.putCloseable(
                             "executionId", executionId)) {

            AgentResult result = chatClient.prompt()
                    .user(userMessage)
                    .tools(customerTools, supportTools)
                    .call()
                    .entity(AgentResult.class);

            validator.validate(result);

            long durationMs =
                    (System.nanoTime() - start) / 1_000_000;

            return new AgentExecutionResponse(
                    executionId,
                    startedAt,
                    durationMs,
                    result
            );
        }
    }
}