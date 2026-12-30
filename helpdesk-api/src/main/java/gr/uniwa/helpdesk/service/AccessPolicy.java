package gr.uniwa.helpdesk.service;

import gr.uniwa.helpdesk.domain.Ticket;
import org.springframework.stereotype.Component;

/** Ποιος βλέπει / χειρίζεται ποιο ticket. Ξεχωριστό bean → ελέγχεται μόνο του. */
@Component
public class AccessPolicy {

    public boolean canSee(Ticket t, CurrentUser u) {
        return u.isAgent() || t.getCustomer().getId().equals(u.id());
    }

    /** Αλλαγή κατάστασης: κάθε agent της ομάδας του ticket (§2). Το project δεν έχει ομάδες, άρα κάθε agent. */
    public boolean canHandle(Ticket t, CurrentUser u) {
        return u.isAgent();
    }

    public boolean isOwner(Ticket t, CurrentUser u) {
        return t.getCustomer().getId().equals(u.id());
    }
}
