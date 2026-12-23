package dev.helpdesk.ticket;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

@Service
@Transactional
public class TicketService {

    private final TicketRepository tickets;

    public TicketService(TicketRepository tickets) {
        this.tickets = tickets;
    }

    @Transactional(readOnly = true)
    public TicketThread thread(Long id) {
        return TicketThread.of(find(id));
    }

    public TicketThread reply(Long id, String message) {
        Ticket ticket = find(id);
        if (ticket.getStatus() == TicketStatus.CLOSED) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ticket " + id + " is closed");
        }
        ticket.reply(message, LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS));
        return TicketThread.of(ticket);
    }

    public TicketThread close(Long id) {
        Ticket ticket = find(id);
        ticket.close();
        return TicketThread.of(ticket);
    }

    private Ticket find(Long id) {
        return tickets.findThread(id).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No ticket " + id));
    }
}
