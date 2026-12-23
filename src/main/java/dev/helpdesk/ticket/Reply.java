package dev.helpdesk.ticket;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "replies", indexes = @Index(name = "idx_replies_ticket", columnList = "ticket_id"))
public class Reply {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ticket_id")
    private Ticket ticket;

    @Column(nullable = false, length = 2000)
    private String message;

    @Column(nullable = false)
    private LocalDateTime sentAt;

    protected Reply() {
    }

    Reply(Ticket ticket, String message, LocalDateTime sentAt) {
        this.ticket = ticket;
        this.message = message;
        this.sentAt = sentAt;
    }

    public Long getId() {
        return id;
    }

    public String getMessage() {
        return message;
    }

    public LocalDateTime getSentAt() {
        return sentAt;
    }
}
