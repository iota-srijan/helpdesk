package dev.helpdesk.inbox;

import dev.helpdesk.ticket.Ticket;
import dev.helpdesk.ticket.TicketRepository;
import jakarta.persistence.EntityManager;
import org.hibernate.Session;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class InboxService {

    static final int BATCH_SIZE = 50;

    private final TicketRepository tickets;
    private final EntityManager em;

    public InboxService(TicketRepository tickets, EntityManager em) {
        this.tickets = tickets;
        this.em = em;
    }

    /** What the real inbox uses. */
    public List<InboxRow> inbox(int page, int size) {
        return load(Loader.PROJECTION, page, size);
    }

    public List<InboxRow> load(Loader loader, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return switch (loader) {
            case NAIVE -> toRows(tickets.findPage(pageable));
            case JOIN_FETCH -> toRows(tickets.findPageWithJoinFetch(pageable));
            case ENTITY_GRAPH -> toRows(tickets.findPageWithEntityGraph(pageable));
            case BATCH -> batch(pageable);
            case PROJECTION -> tickets.findInboxRows(pageable);
            case IN_MEMORY_PAGING -> toRows(tickets.findPageInMemory(pageable));
            case TWO_STEP -> toRows(tickets.findByIds(tickets.findPageOfIds(pageable)));
        };
    }

    /**
     * Same query and same loop as NAIVE. When the first lazy customer or reply list is opened,
     * Hibernate fills up to BATCH_SIZE of the waiting ones with a single query.
     * App-wide version: spring.jpa.properties.hibernate.default_batch_fetch_size
     */
    private List<InboxRow> batch(Pageable page) {
        em.unwrap(Session.class).setFetchBatchSize(BATCH_SIZE);
        return toRows(tickets.findPage(page));
    }

    private static List<InboxRow> toRows(List<Ticket> found) {
        return found.stream().map(InboxRow::of).toList();
    }
}
