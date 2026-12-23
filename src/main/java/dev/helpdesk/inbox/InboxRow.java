package dev.helpdesk.inbox;

import dev.helpdesk.ticket.Reply;
import dev.helpdesk.ticket.Ticket;
import dev.helpdesk.ticket.TicketStatus;

import java.time.LocalDateTime;
import java.util.Comparator;

/** One line of the inbox screen. */
public record InboxRow(Long id, String subject, String customer, TicketStatus status,
                       long replies, LocalDateTime lastReplyAt) {

    /**
     * Looks harmless, but this is where N+1 happens: getCustomer().getName() and
     * getReplies() each run a query if that data was not loaded beforehand.
     */
    static InboxRow of(Ticket ticket) {
        return new InboxRow(
                ticket.getId(),
                ticket.getSubject(),
                ticket.getCustomer().getName(),
                ticket.getStatus(),
                ticket.getReplies().size(),
                ticket.getReplies().stream().map(Reply::getSentAt).max(Comparator.naturalOrder()).orElse(null));
    }
}
