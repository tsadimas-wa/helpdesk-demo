package gr.uniwa.helpdesk.notify;

import gr.uniwa.helpdesk.domain.Ticket;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "helpdesk.notifications.channel", havingValue = "log", matchIfMissing = true)
public class LogTicketNotifier implements TicketNotifier {

    private static final Logger log = LoggerFactory.getLogger(LogTicketNotifier.class);

    @Override
    public void ticketChanged(Ticket ticket, String event) {
        log.info("[notify] {} {} → {}", ticket.getNumber(), event, ticket.getStatus());
    }
}
