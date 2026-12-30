package gr.uniwa.helpdesk.service;

import gr.uniwa.helpdesk.domain.*;
import gr.uniwa.helpdesk.notify.TicketNotifier;
import gr.uniwa.helpdesk.persistence.AppUserRepository;
import gr.uniwa.helpdesk.persistence.CommentRepository;
import gr.uniwa.helpdesk.persistence.TicketRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.util.EnumSet;
import java.util.List;

@Service
@Transactional                                   // κάθε public μέθοδος = μία συναλλαγή
public class TicketService {

    private static final ZoneId ATHENS = ZoneId.of("Europe/Athens");   // το έτος του αριθμού (FR-11)

    private final TicketRepository tickets;
    private final CommentRepository comments;
    private final AppUserRepository users;
    private final AccessPolicy access;
    private final TicketNotifier notifier;
    private final Clock clock;

    // Constructor injection: ένας constructor → δεν χρειάζεται @Autowired.
    public TicketService(TicketRepository tickets, CommentRepository comments, AppUserRepository users,
                         AccessPolicy access, TicketNotifier notifier, Clock clock) {
        this.tickets = tickets;
        this.comments = comments;
        this.users = users;
        this.access = access;
        this.notifier = notifier;
        this.clock = clock;
    }

    public Ticket create(String title, String description, Priority priority, CurrentUser by) {
        AppUser customer = users.findById(by.id()).orElseThrow();
        Instant now = clock.instant();
        String number = "HD-%d-%05d".formatted(now.atZone(ATHENS).getYear(), tickets.nextNumber());
        Ticket ticket = tickets.save(Ticket.open(number, title, description, priority, customer, now));
        notifier.ticketChanged(ticket, "created");
        return ticket;
    }

    @Transactional(readOnly = true)
    public Ticket get(String number, CurrentUser by) {
        return load(number, by);
    }

    @Transactional(readOnly = true)
    public Page<Ticket> list(CurrentUser by, Pageable pageable) {
        return by.isAgent()
                ? tickets.findAllBy(pageable)
                : tickets.findByCustomerId(by.id(), pageable);
    }

    public Ticket claim(String number, CurrentUser by) {
        Ticket ticket = load(number, by);
        AppUser agent = users.findById(by.id()).orElseThrow();
        ticket.claim(agent, clock.instant());    // ο κανόνας ζει στο domain
        notifier.ticketChanged(ticket, "claimed");
        return ticket;                           // καμία save(): το Hibernate κάνει dirty checking στο commit
    }

    public Ticket resolve(String number, String comment, CurrentUser by) {
        Ticket ticket = load(number, by);
        if (!access.canHandle(ticket, by)) {
            throw new AccessDeniedException("Μόνο agent μπορεί να επιλύσει ένα ticket");
        }
        Instant now = clock.instant();
        comments.save(ticket.addComment(users.getReferenceById(by.id()), comment, Visibility.PUBLIC, now));
        ticket.resolve(now);
        notifier.ticketChanged(ticket, "resolved");
        return ticket;
    }

    public Ticket confirm(String number, CurrentUser by) {
        Ticket ticket = load(number, by);
        if (!access.isOwner(ticket, by)) {
            throw new AccessDeniedException("Μόνο ο πελάτης επιβεβαιώνει την επίλυση");
        }
        ticket.confirm(clock.instant());
        notifier.ticketChanged(ticket, "closed");
        return ticket;
    }

    public Comment addComment(String number, String body, Visibility visibility, CurrentUser by) {
        Ticket ticket = load(number, by);
        if (visibility == Visibility.INTERNAL && !by.isAgent()) {
            throw new AccessDeniedException("Εσωτερικά σχόλια γράφουν μόνο οι agents");
        }
        AppUser author = users.findById(by.id()).orElseThrow();
        return comments.save(ticket.addComment(author, body, visibility, clock.instant()));
    }

    @Transactional(readOnly = true)
    public List<Comment> comments(String number, CurrentUser by) {
        Ticket ticket = load(number, by);
        var visible = by.isAgent() ? EnumSet.allOf(Visibility.class) : EnumSet.of(Visibility.PUBLIC);
        return comments.findByTicketIdAndVisibilityInOrderByCreatedAt(ticket.getId(), visible);
    }

    /** 404 και όταν υπάρχει αλλά δεν επιτρέπεται να το δει: δεν αποκαλύπτουμε ότι υπάρχει. */
    private Ticket load(String number, CurrentUser by) {
        return tickets.findByNumber(number)
                .filter(t -> access.canSee(t, by))
                .orElseThrow(() -> new TicketNotFoundException(number));
    }
}
