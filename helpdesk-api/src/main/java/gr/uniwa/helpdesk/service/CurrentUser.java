package gr.uniwa.helpdesk.service;

import gr.uniwa.helpdesk.domain.Role;

/** Ο συνδεδεμένος χρήστης, όπως τον βλέπει το service (ανεξάρτητα από JWT/session). */
public record CurrentUser(Long id, String username, Role role) {

    public boolean isAgent() {
        return role == Role.AGENT || role == Role.ADMIN;
    }
}
