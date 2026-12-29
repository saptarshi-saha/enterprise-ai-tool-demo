package org.example.ai.approval;

import org.example.ai.support.SupportService;
import org.example.ai.support.SupportTicket;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Service
public class ApprovalService {

    private final SupportService supportService;

    private final Map<String, ApprovalRequest> approvals =
            new HashMap<>();

    private final Map<ApprovalBusinessKey, String> businessKeyIndex =
            new HashMap<>();

    public ApprovalService(SupportService supportService) {
        this.supportService = supportService;
    }

    public synchronized ApprovalRequest requestTicket(
            String customerId,
            String orderId,
            IssueType issueType,
            String description) {

        if (customerId == null || customerId.isBlank()
                || orderId == null || orderId.isBlank()
                || issueType == null
                || description == null || description.isBlank()) {

            throw new IllegalArgumentException(
                    "All request fields are required");
        }

        customerId = customerId.trim();
        orderId = orderId.trim();

        ApprovalBusinessKey key = new ApprovalBusinessKey(
                customerId,
                orderId,
                issueType
        );

        String existingApprovalId = businessKeyIndex.get(key);

        if (existingApprovalId != null) {
            return approvals.get(existingApprovalId);
        }

        String approvalId = UUID.randomUUID().toString();
        Instant now = Instant.now();

        ApprovalRequest request = new ApprovalRequest(
                approvalId,
                customerId,
                orderId,
                issueType,
                description,
                ApprovalStatus.PENDING,
                now,
                now,
                null
        );

        approvals.put(approvalId, request);
        businessKeyIndex.put(key, approvalId);

        return request;
    }

    public synchronized ApprovalRequest approve(
            String approvalId) {

        ApprovalRequest request = getApproval(approvalId);

        if (request.status() == ApprovalStatus.APPROVED) {
            return request;
        }

        if (request.status() == ApprovalStatus.REJECTED) {
            throw new IllegalStateException(
                    "Rejected approval cannot be executed");
        }

        SupportTicket ticket = supportService.createTicket(
                request.customerId(),
                request.description()
        );

        ApprovalRequest approved = new ApprovalRequest(
                request.approvalId(),
                request.customerId(),
                request.orderId(),
                request.issueType(),
                request.description(),
                ApprovalStatus.APPROVED,
                request.createdAt(),
                Instant.now(),
                ticket.ticketId()
        );

        approvals.put(approvalId, approved);

        return approved;
    }

    public synchronized ApprovalRequest reject(
            String approvalId) {

        ApprovalRequest request = getApproval(approvalId);

        if (request.status() == ApprovalStatus.APPROVED) {
            throw new IllegalStateException(
                    "Approved request cannot be rejected");
        }

        if (request.status() == ApprovalStatus.REJECTED) {
            return request;
        }

        ApprovalRequest rejected = new ApprovalRequest(
                request.approvalId(),
                request.customerId(),
                request.orderId(),
                request.issueType(),
                request.description(),
                ApprovalStatus.REJECTED,
                request.createdAt(),
                Instant.now(),
                null
        );

        approvals.put(approvalId, rejected);

        return rejected;
    }

    public synchronized ApprovalRequest getApproval(
            String approvalId) {

        ApprovalRequest request = approvals.get(approvalId);

        if (request == null) {
            throw new IllegalArgumentException(
                    "Approval not found: " + approvalId);
        }

        return request;
    }
}