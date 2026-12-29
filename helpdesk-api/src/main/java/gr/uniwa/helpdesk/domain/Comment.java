package gr.uniwa.helpdesk.domain;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
public class Comment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Η πλευρά "many" κρατά το foreign key (ticket_id). LAZY: φόρτωσε το ticket μόνο αν ζητηθεί.
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ticket_id")
    private Ticket ticket;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "author_id")
    private AppUser author;

    @Column(nullable = false, length = 4000)
    private String body;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private Visibility visibility;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected Comment() { }

    Comment(Ticket ticket, AppUser author, String body, Visibility visibility, Instant now) {
        this.ticket = ticket;
        this.author = author;
        this.body = body;
        this.visibility = visibility;
        this.createdAt = now;
    }

    public Long getId() { return id; }
    public Ticket getTicket() { return ticket; }
    public AppUser getAuthor() { return author; }
    public String getBody() { return body; }
    public Visibility getVisibility() { return visibility; }
    public Instant getCreatedAt() { return createdAt; }
}
