package gr.uniwa.helpdesk.service;

import gr.uniwa.helpdesk.domain.Role;

/** Ο συνδεδεμένος χρήστης, όπως τον βλέπει το service (ανεξάρτητα από JWT/session). */
public record CurrentUser(Long id, String username, Role role) {

    /** Ο admin διαχειρίζεται χρήστες και ρυθμίσεις: δεν βλέπει και δεν χειρίζεται tickets (§2). */
    public boolean isAgent() {
        return role == Role.AGENT;
    }
}
