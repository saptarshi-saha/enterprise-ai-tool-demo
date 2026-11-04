package org.example.ai.approval;

import java.time.Instant;

public record ApprovalRequest(
        String approvalId,
        String customerId,
        String description,
        String status,
        Instant createdAt
) {}