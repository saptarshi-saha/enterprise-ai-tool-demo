package org.example.ai.approval;

import java.time.Instant;

public record ApprovalRequest(
        String approvalId,
        String customerId,
        String orderId,
        IssueType issueType,
        String description,
        ApprovalStatus status,
        Instant createdAt,
        Instant updatedAt,
        String ticketId
) {}