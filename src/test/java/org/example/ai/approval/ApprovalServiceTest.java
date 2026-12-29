package org.example.ai.approval;

import org.example.ai.support.SupportService;
import org.example.ai.support.SupportTicket;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ApprovalServiceTest {

    private final SupportService supportService =
            mock(SupportService.class);

    private final ApprovalService approvalService =
            new ApprovalService(supportService);

    private ApprovalRequest createRequest() {
        return approvalService.requestTicket(
                "123",
                "1002",
                IssueType.DELIVERY_DELAY,
                "Order is delayed"
        );
    }

    @Test
    void shouldPreventDuplicateApprovals() {

        ApprovalRequest first = createRequest();
        ApprovalRequest second = createRequest();

        assertEquals(
                first.approvalId(),
                second.approvalId()
        );

        verifyNoInteractions(supportService);
    }

    @Test
    void shouldPreventDuplicateTicketCreation() {

        SupportTicket ticket = mock(SupportTicket.class);

        when(ticket.ticketId()).thenReturn("TICKET-001");

        when(supportService.createTicket(anyString(), anyString()))
                .thenReturn(ticket);

        ApprovalRequest request = createRequest();

        ApprovalRequest first =
                approvalService.approve(request.approvalId());

        ApprovalRequest second =
                approvalService.approve(request.approvalId());

        assertEquals(first.ticketId(), second.ticketId());

        assertEquals(
                ApprovalStatus.APPROVED,
                second.status()
        );

        verify(supportService, times(1))
                .createTicket(anyString(), anyString());
    }

    @Test
    void shouldPreventApprovalAfterRejection() {

        ApprovalRequest request = createRequest();

        approvalService.reject(request.approvalId());

        assertThrows(
                IllegalStateException.class,
                () -> approvalService.approve(request.approvalId())
        );

        verifyNoInteractions(supportService);
    }

    @Test
    void shouldRetainPendingStateOnFailure() {

        ApprovalRequest request = createRequest();

        when(supportService.createTicket(anyString(), anyString()))
                .thenThrow(new RuntimeException("Service unavailable"));

        assertThrows(
                RuntimeException.class,
                () -> approvalService.approve(request.approvalId())
        );

        assertEquals(
                ApprovalStatus.PENDING,
                approvalService.getApproval(
                        request.approvalId()
                ).status()
        );
    }
}