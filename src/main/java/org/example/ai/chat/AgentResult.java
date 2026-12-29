package org.example.ai.chat;

import java.util.List;

public record AgentResult(
        String customerId,
        AgentOutcome outcome,
        String summary,
        int totalOrders,
        int delayedOrders,
        List<OrderFinding> orders,
        List<ApprovalFinding> approvals,
        List<String> errors
) {}