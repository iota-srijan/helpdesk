package dev.helpdesk.ticket;

import dev.helpdesk.inbox.InboxRow;
import jakarta.persistence.QueryHint;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.QueryHints;

import java.util.List;
import java.util.Optional;

public interface TicketRepository extends JpaRepository<Ticket, Long> {

    /** Tickets only. The customer and the replies stay lazy. */
    @Query("select t from Ticket t order by t.id desc")
    List<Ticket> findPage(Pageable page);

    /** "left" keeps tickets that have no replies yet. */
    @Query("""
            select t from Ticket t
            join fetch t.customer
            left join fetch t.replies
            order by t.id desc
            """)
    List<Ticket> findPageWithJoinFetch(Pageable page);

    @EntityGraph(attributePaths = {"customer", "replies"})
    @Query("select t from Ticket t order by t.id desc")
    List<Ticket> findPageWithEntityGraph(Pageable page);

    /**
     * The join fetch above as Hibernate ran it before 7.4: read every row, then
     * cut out the page in memory. The hint switches that old behaviour back on.
     */
    @QueryHints(@QueryHint(name = "org.hibernate.limitInMemory", value = "true"))
    @Query("""
            select t from Ticket t
            join fetch t.customer
            left join fetch t.replies
            order by t.id desc
            """)
    List<Ticket> findPageInMemory(Pageable page);

    @Query("select t.id from Ticket t order by t.id desc")
    List<Long> findPageOfIds(Pageable page);

    @Query("""
            select t from Ticket t
            join fetch t.customer
            left join fetch t.replies
            where t.id in :ids
            order by t.id desc
            """)
    List<Ticket> findByIds(List<Long> ids);

    /** The database does the counting. No entity is created. */
    @Query("""
            select new dev.helpdesk.inbox.InboxRow(
                t.id, t.subject, c.name, t.status, count(r), max(r.sentAt))
            from Ticket t
            join t.customer c
            left join t.replies r
            group by t.id, t.subject, c.name, t.status
            order by t.id desc
            """)
    List<InboxRow> findInboxRows(Pageable page);

    /** One ticket with everything the thread screen shows. */
    @EntityGraph(attributePaths = {"customer", "replies"})
    @Query("select t from Ticket t where t.id = :id")
    Optional<Ticket> findThread(Long id);
}
