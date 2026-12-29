package org.example.ai.chat;

import org.example.ai.approval.ApprovalRequest;
import org.example.ai.approval.ApprovalService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.Objects;

@Component
public class AgentResultValidator {

    private static final Logger log =
            LoggerFactory.getLogger(AgentResultValidator.class);

    private final ApprovalService approvalService;

    public AgentResultValidator(
            ApprovalService approvalService) {

        this.approvalService = approvalService;
    }

    public void validate(AgentResult result) {

        if (result == null) {
            throw new IllegalStateException(
                    "Agent returned no result");
        }

        if (result.outcome() == null) {
            throw new IllegalStateException(
                    "Agent outcome is missing");
        }

        if (result.totalOrders() < 0
                || result.delayedOrders() < 0
                || result.delayedOrders() > result.totalOrders()) {

            throw new IllegalStateException(
                    "Invalid order counts");
        }

        if (result.orders() == null
                || result.approvals() == null
                || result.errors() == null) {

            throw new IllegalStateException(
                    "Response collections must not be null");
        }

        for (ApprovalFinding finding : result.approvals()) {

            ApprovalRequest actual =
                    approvalService.getApproval(
                            finding.approvalId());

            validateField(
                    "customerId",
                    actual.customerId(),
                    result.customerId());

            validateField(
                    "orderId",
                    actual.orderId(),
                    finding.orderId());

            validateField(
                    "issueType",
                    actual.issueType().name(),
                    finding.issueType());

            validateField(
                    "status",
                    actual.status().name(),
                    finding.status());

            validateField(
                    "ticketId",
                    actual.ticketId(),
                    finding.ticketId());
        }
    }
    private void validateField(
            String field,
            Object expected,
            Object actual) {

        if (!Objects.equals(expected, actual)) {

            log.error(
                    "Validation failed: field={}, expected=[{}], actual=[{}]",
                    field,
                    expected,
                    actual
            );

            throw new IllegalStateException(
                    "Approval validation failed for field: " + field
            );
        }
    }
}