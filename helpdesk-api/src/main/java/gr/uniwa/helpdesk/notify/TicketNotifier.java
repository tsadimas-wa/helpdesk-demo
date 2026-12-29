package gr.uniwa.helpdesk.notify;

import gr.uniwa.helpdesk.domain.Ticket;

/** Το service εξαρτάται από αυτό το interface· ποια υλοποίηση θα πάρει το αποφασίζει το Spring. */
public interface TicketNotifier {
    void ticketChanged(Ticket ticket, String event);
}
