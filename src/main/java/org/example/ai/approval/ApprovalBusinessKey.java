package org.example.ai.approval;

public record ApprovalBusinessKey(
        String customerId,
        String orderId,
        IssueType issueType
) {}