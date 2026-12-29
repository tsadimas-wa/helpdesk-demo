package gr.uniwa.helpdesk.domain;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Unit tests: καθαρή Java, χωρίς Spring, χωρίς βάση. Τρέχουν σε χιλιοστά του δευτερολέπτου. */
class TicketTest {

    private final Instant now = Instant.parse("2026-12-11T10:00:00Z");
    private final AppUser maria = new AppUser("maria", "Μαρία", "x", Role.CUSTOMER);
    private final AppUser eleni = new AppUser("eleni", "Ελένη", "x", Role.AGENT);

    private Ticket newTicket() {
        return Ticket.open("HD-2026-000001", "Δεν συνδέομαι", "Λάθος κωδικός", Priority.HIGH, maria, now);
    }

    @ParameterizedTest
    @CsvSource({
            "OPEN, IN_PROGRESS, true",
            "OPEN, RESOLVED, false",
            "IN_PROGRESS, RESOLVED, true",
            "RESOLVED, CLOSED, true",
            "CLOSED, OPEN, false"})
    void transitions(TicketStatus from, TicketStatus to, boolean allowed) {
        assertThat(from.canMoveTo(to)).isEqualTo(allowed);
    }

    @Test
    void newTicketIsOpen() {
        assertThat(newTicket().getStatus()).isEqualTo(TicketStatus.OPEN);
    }

    @Test
    void claimAssignsAgentAndStartsWork() {
        Ticket t = newTicket();
        t.claim(eleni, now);
        assertThat(t.getStatus()).isEqualTo(TicketStatus.IN_PROGRESS);
        assertThat(t.getAssignee()).isSameAs(eleni);
    }

    @Test
    void cannotResolveAnOpenTicket() {
        Ticket t = newTicket();
        assertThatThrownBy(() -> t.resolve(now))
                .isInstanceOf(InvalidTransitionException.class)
                .hasMessageContaining("OPEN → RESOLVED");
    }

    @Test
    void cannotClaimTwice() {
        Ticket t = newTicket();
        t.claim(eleni, now);
        assertThatThrownBy(() -> t.claim(eleni, now)).isInstanceOf(AlreadyClaimedException.class);
    }
}
