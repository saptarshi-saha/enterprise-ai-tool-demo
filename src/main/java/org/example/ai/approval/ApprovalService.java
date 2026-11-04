package org.example.ai.approval;

import org.example.ai.support.SupportService;
import org.example.ai.support.SupportTicket;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class ApprovalService {

    private final SupportService supportService;

    private final Map<String, ApprovalRequest> pending =
            new ConcurrentHashMap<>();

    public ApprovalService(SupportService supportService) {
        this.supportService = supportService;
    }

    public ApprovalRequest requestTicket(
            String customerId,
            String description) {

        String id = UUID.randomUUID().toString();

        ApprovalRequest request = new ApprovalRequest(
                id,
                customerId,
                description,
                "PENDING",
                Instant.now()
        );

        pending.put(id, request);

        return request;
    }

    public SupportTicket approve(String approvalId) {

        ApprovalRequest request = pending.remove(approvalId);

        if (request == null) {
            throw new IllegalArgumentException(
                    "Approval not found or already processed"
            );
        }

        return supportService.createTicket(
                request.customerId(),
                request.description()
        );
    }
}