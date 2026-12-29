package gr.uniwa.helpdesk.domain;

/** Ρίχνεται όταν ζητηθεί μετάβαση που δεν επιτρέπει το state machine. */
public class InvalidTransitionException extends RuntimeException {
    private final TicketStatus from;
    private final TicketStatus to;

    public InvalidTransitionException(TicketStatus from, TicketStatus to) {
        super("Δεν επιτρέπεται η μετάβαση " + from + " → " + to);
        this.from = from;
        this.to = to;
    }

    public TicketStatus from() { return from; }
    public TicketStatus to() { return to; }
}
