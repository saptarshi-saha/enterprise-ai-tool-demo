package org.example.ai.chat;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/agent")
public class AgentController {

    private final CustomerSupportAgent agent;

    public AgentController(CustomerSupportAgent agent) {
        this.agent = agent;
    }

    @PostMapping("/execute")
    public AgentExecutionResponse execute(@RequestBody AgentRequest request) {
        return agent.execute(request.message());
    }

    public record AgentRequest(String message) {}
}