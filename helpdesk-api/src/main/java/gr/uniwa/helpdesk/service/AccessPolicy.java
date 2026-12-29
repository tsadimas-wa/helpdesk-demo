package gr.uniwa.helpdesk.service;

import gr.uniwa.helpdesk.domain.Ticket;
import org.springframework.stereotype.Component;

/** Ποιος βλέπει / χειρίζεται ποιο ticket. Ξεχωριστό bean → ελέγχεται μόνο του. */
@Component
public class AccessPolicy {

    public boolean canSee(Ticket t, CurrentUser u) {
        return u.isAgent() || t.getCustomer().getId().equals(u.id());
    }

    public boolean isOwner(Ticket t, CurrentUser u) {
        return t.getCustomer().getId().equals(u.id());
    }

    public boolean isAssignee(Ticket t, CurrentUser u) {
        return t.getAssignee() != null && t.getAssignee().getId().equals(u.id());
    }
}
