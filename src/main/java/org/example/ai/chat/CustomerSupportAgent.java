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

    public CustomerSupportAgent(
            ChatClient.Builder builder,
            CustomerTools customerTools,
            SupportTools supportTools) {

        this.chatClient = builder
                .defaultSystem(AgentInstructions.CUSTOMER_SUPPORT)
                .build();

        this.customerTools = customerTools;
        this.supportTools = supportTools;
    }

    public String execute(String userMessage) {

        return chatClient.prompt()
                .user(userMessage)
                .tools(customerTools, supportTools)
                .call()
                .content();
    }
}