package gr.uniwa.helpdesk.persistence;

import gr.uniwa.helpdesk.domain.Ticket;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface TicketRepository extends JpaRepository<Ticket, Long> {

    // @EntityGraph: φέρε customer και assignee με ένα JOIN (αποφυγή N+1 και LazyInitializationException).
    @EntityGraph(attributePaths = {"customer", "assignee"})
    Optional<Ticket> findByNumber(String number);

    @EntityGraph(attributePaths = {"customer", "assignee"})
    Page<Ticket> findByCustomerId(Long customerId, Pageable pageable);

    @EntityGraph(attributePaths = {"customer", "assignee"})
    Page<Ticket> findAllBy(Pageable pageable);

    // Native query όταν το JPQL δεν αρκεί (εδώ: τιμή από sequence της βάσης).
    @Query(value = "select nextval('ticket_number_seq')", nativeQuery = true)
    long nextNumber();
}
