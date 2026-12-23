package dev.helpdesk.web;

import dev.helpdesk.inbox.InboxRow;
import dev.helpdesk.inbox.InboxService;
import dev.helpdesk.ticket.TicketService;
import dev.helpdesk.ticket.TicketThread;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tickets")
public class TicketController {

    public record NewReply(@NotBlank @Size(max = 2000) String message) {
    }

    private final InboxService inbox;
    private final TicketService tickets;

    public TicketController(InboxService inbox, TicketService tickets) {
        this.inbox = inbox;
        this.tickets = tickets;
    }

    @GetMapping
    public List<InboxRow> inbox(@RequestParam(defaultValue = "0") @Min(0) int page,
                                @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {
        return inbox.inbox(page, size);
    }

    @GetMapping("/{id}")
    public TicketThread thread(@PathVariable Long id) {
        return tickets.thread(id);
    }

    @PostMapping("/{id}/replies")
    public TicketThread reply(@PathVariable Long id, @Valid @RequestBody NewReply reply) {
        return tickets.reply(id, reply.message());
    }

    @PostMapping("/{id}/close")
    public TicketThread close(@PathVariable Long id) {
        return tickets.close(id);
    }
}
