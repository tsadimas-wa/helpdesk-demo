package gr.uniwa.helpdesk.service;

public class TicketNotFoundException extends RuntimeException {
    public TicketNotFoundException(String number) {
        super("Δεν βρέθηκε το ticket " + number);
    }
}
