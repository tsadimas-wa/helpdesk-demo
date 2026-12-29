package gr.uniwa.helpdesk.persistence;

import gr.uniwa.helpdesk.domain.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.data.domain.PageRequest;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Slice test: φορτώνει ΜΟΝΟ JPA + Flyway + repositories (όχι web, όχι security).
 * Κάθε test τρέχει σε συναλλαγή που γίνεται rollback στο τέλος.
 */
@DataJpaTest(properties =  // δική της βάση: το TicketApiTest γράφει μόνιμα χρήστες στη «helpdesk»
        "spring.datasource.url=jdbc:h2:mem:helpdesk-repository;MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE;DEFAULT_NULL_ORDERING=HIGH")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)  // η H2 του properties, όχι μια τυχαία
class TicketRepositoryTest {

    @Autowired TicketRepository tickets;
    @Autowired TestEntityManager em;

    @Test
    void findByNumberLoadsCustomerEagerlyViaEntityGraph() {
        AppUser maria = em.persist(new AppUser("maria", "Μαρία", "x", Role.CUSTOMER));
        tickets.save(Ticket.open("HD-2026-000001", "Τίτλος", "Περιγραφή", Priority.LOW, maria, Instant.now()));
        em.flush();
        em.clear();                               // άδειασε το persistence context: θα διαβάσει από τη βάση

        Ticket found = tickets.findByNumber("HD-2026-000001").orElseThrow();
        em.clear();                               // detached: χωρίς @EntityGraph εδώ θα είχαμε LazyInitializationException

        assertThat(found.getCustomer().getDisplayName()).isEqualTo("Μαρία");
    }

    @Test
    void customersSeeOnlyTheirOwnTickets() {
        AppUser maria = em.persist(new AppUser("maria", "Μαρία", "x", Role.CUSTOMER));
        AppUser nikos = em.persist(new AppUser("nikos", "Νίκος", "x", Role.CUSTOMER));
        tickets.save(Ticket.open("HD-2026-000001", "α", "α", Priority.LOW, maria, Instant.now()));
        tickets.save(Ticket.open("HD-2026-000002", "β", "β", Priority.LOW, nikos, Instant.now()));

        var page = tickets.findByCustomerId(maria.getId(), PageRequest.of(0, 10));

        assertThat(page.getContent()).extracting(Ticket::getNumber).containsExactly("HD-2026-000001");
    }

    @Test
    void sequenceGivesIncreasingNumbers() {
        long a = tickets.nextNumber();
        long b = tickets.nextNumber();
        assertThat(b).isGreaterThan(a);
    }
}
