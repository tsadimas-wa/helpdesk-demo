package gr.uniwa.helpdesk.notify;

import gr.uniwa.helpdesk.domain.Ticket;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/** Ενεργό μόνο με helpdesk.notifications.channel=email. Εδώ απλώς προσομοιώνει την αποστολή. */
@Component
@ConditionalOnProperty(name = "helpdesk.notifications.channel", havingValue = "email")
public class EmailTicketNotifier implements TicketNotifier {

    private static final Logger log = LoggerFactory.getLogger(EmailTicketNotifier.class);

    @Override
    public void ticketChanged(Ticket ticket, String event) {
        log.info("[email] προς {}: το {} άλλαξε ({})",
                ticket.getCustomer().getUsername(), ticket.getNumber(), event);
    }
}
