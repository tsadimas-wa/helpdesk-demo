package gr.uniwa.helpdesk.domain;

import java.util.Map;
import java.util.Set;

/** Οι καταστάσεις ενός ticket και οι επιτρεπτές μεταβάσεις (state machine). */
public enum TicketStatus {
    OPEN, IN_PROGRESS, PENDING, RESOLVED, CLOSED;

    private static final Map<TicketStatus, Set<TicketStatus>> ALLOWED = Map.of(
            OPEN,        Set.of(IN_PROGRESS),
            IN_PROGRESS, Set.of(OPEN, PENDING, RESOLVED),
            PENDING,     Set.of(IN_PROGRESS),
            RESOLVED,    Set.of(CLOSED, IN_PROGRESS),
            CLOSED,      Set.of());

    public boolean canMoveTo(TicketStatus target) {
        return ALLOWED.get(this).contains(target);
    }
}
