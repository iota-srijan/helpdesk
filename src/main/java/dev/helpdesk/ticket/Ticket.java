package dev.helpdesk.ticket;

import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "tickets")
public class Ticket {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String subject;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TicketStatus status = TicketStatus.OPEN;

    // @ManyToOne is EAGER by default, so LAZY has to be asked for
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "customer_id")
    private Customer customer;

    // Collections are LAZY by default
    @OneToMany(mappedBy = "ticket", cascade = CascadeType.PERSIST)
    @OrderBy("id")
    private List<Reply> replies = new ArrayList<>();

    protected Ticket() {
    }

    public Ticket(String subject, Customer customer) {
        this.subject = subject;
        this.customer = customer;
    }

    public void reply(String message, LocalDateTime sentAt) {
        replies.add(new Reply(this, message, sentAt));
    }

    public void close() {
        status = TicketStatus.CLOSED;
    }

    public Long getId() {
        return id;
    }

    public String getSubject() {
        return subject;
    }

    public TicketStatus getStatus() {
        return status;
    }

    public Customer getCustomer() {
        return customer;
    }

    public List<Reply> getReplies() {
        return replies;
    }
}
