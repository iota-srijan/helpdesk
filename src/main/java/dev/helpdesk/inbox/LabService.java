package dev.helpdesk.inbox;

import dev.helpdesk.sql.QueryLog;
import jakarta.persistence.EntityManager;
import org.hibernate.Session;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Runs one loader and reports what it cost. Only the demo page uses this. */
@Service
public class LabService {

    /** @param entities how many entity objects Hibernate had to build and keep in memory */
    public record Result(Loader loader, int queries, int entities, List<String> sql, List<InboxRow> rows) {
    }

    private final InboxService inbox;
    private final EntityManager em;

    public LabService(InboxService inbox, EntityManager em) {
        this.inbox = inbox;
        this.em = em;
    }

    /** One transaction means one new persistence context, so runs cannot help each other. */
    @Transactional(readOnly = true)
    public Result run(Loader loader, int page, int size) {
        QueryLog.start();
        List<InboxRow> rows = inbox.load(loader, page, size);
        List<String> sql = QueryLog.statements();
        int entities = em.unwrap(Session.class).getStatistics().getEntityCount();
        return new Result(loader, sql.size(), entities, sql, rows);
    }
}
