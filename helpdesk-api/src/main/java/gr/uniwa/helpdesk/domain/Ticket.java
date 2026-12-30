package gr.uniwa.helpdesk.domain;

import jakarta.persistence.*;
import java.time.Instant;

/**
 * Rich domain entity: οι μεταβάσεις κατάστασης γίνονται ΜΟΝΟ μέσα από μεθόδους
 * που ελέγχουν τους κανόνες (δεν υπάρχει setStatus).
 */
@Entity
public class Ticket {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 20)
    private String number;                       // π.χ. HD-2026-00042

    @Column(nullable = false, length = 200)
    private String title;

    @Column(nullable = false, length = 5000)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private Priority priority;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TicketStatus status;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "customer_id")
    private AppUser customer;

    @ManyToOne(fetch = FetchType.LAZY)           // optional: μπορεί να μην έχει ανατεθεί
    @JoinColumn(name = "assignee_id")
    private AppUser assignee;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @Column(name = "resolved_at")
    private Instant resolvedAt;

    @Version                                     // optimistic locking: δύο ταυτόχρονες αλλαγές → μία αποτυγχάνει
    private long version;

    protected Ticket() { }

    /** Factory method: ένα νέο ticket ξεκινά πάντα OPEN. */
    public static Ticket open(String number, String title, String description,
                              Priority priority, AppUser customer, Instant now) {
        Ticket t = new Ticket();
        t.number = number;
        t.title = title;
        t.description = description;
        t.priority = priority;
        t.customer = customer;
        t.status = TicketStatus.OPEN;
        t.createdAt = now;
        t.updatedAt = now;
        return t;
    }

    public void claim(AppUser agent, Instant now) {
        if (status == TicketStatus.IN_PROGRESS && assignee != null) {
            throw new AlreadyClaimedException(number);
        }
        moveTo(TicketStatus.IN_PROGRESS, now);
        this.assignee = agent;
    }

    public void resolve(Instant now) {
        moveTo(TicketStatus.RESOLVED, now);
        this.resolvedAt = now;
    }

    public void confirm(Instant now) {
        if (status != TicketStatus.RESOLVED) {   // και το PENDING πηγαίνει στο CLOSED, αλλά μόνο μετά από 14 ημέρες
            throw new InvalidTransitionException(status, TicketStatus.CLOSED);
        }
        moveTo(TicketStatus.CLOSED, now);
    }

    /**
     * Η σχέση Ticket–Comment χαρτογραφείται μόνο από την πλευρά του Comment (@ManyToOne).
     * Τα σχόλια τα διαβάζουμε με query (CommentRepository), όχι με μια συλλογή που μεγαλώνει χωρίς όριο.
     */
    public Comment addComment(AppUser author, String body, Visibility visibility, Instant now) {
        this.updatedAt = now;
        return new Comment(this, author, body, visibility, now);
    }

    private void moveTo(TicketStatus target, Instant now) {
        if (!status.canMoveTo(target)) {
            throw new InvalidTransitionException(status, target);
        }
        this.status = target;
        this.updatedAt = now;
    }

    public Long getId() { return id; }
    public String getNumber() { return number; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public Priority getPriority() { return priority; }
    public TicketStatus getStatus() { return status; }
    public AppUser getCustomer() { return customer; }
    public AppUser getAssignee() { return assignee; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
    public Instant getResolvedAt() { return resolvedAt; }
    public long getVersion() { return version; }
}
