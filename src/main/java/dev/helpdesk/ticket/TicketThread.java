package dev.helpdesk.ticket;

import java.time.LocalDateTime;
import java.util.List;

public record TicketThread(Long id, String subject, String customer, TicketStatus status, List<Message> replies) {

    public record Message(String message, LocalDateTime sentAt) {
    }

    static TicketThread of(Ticket ticket) {
        return new TicketThread(ticket.getId(), ticket.getSubject(), ticket.getCustomer().getName(),
                ticket.getStatus(),
                ticket.getReplies().stream().map(r -> new Message(r.getMessage(), r.getSentAt())).toList());
    }
}
