package org.example.ai.chat;

import java.time.Instant;

public record AgentExecutionResponse(
        String executionId,
        Instant startedAt,
        long durationMs,
        AgentResult result
) {}