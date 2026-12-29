package org.example.ai.chat;

public record ApprovalFinding(
        String approvalId,
        String orderId,
        String issueType,
        String status,
        String ticketId
) {
    public ApprovalFinding {
        if (ticketId != null && ticketId.isBlank()) {
            ticketId = null;
        }
    }
}