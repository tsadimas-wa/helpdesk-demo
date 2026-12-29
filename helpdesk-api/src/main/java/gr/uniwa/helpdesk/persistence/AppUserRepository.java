package gr.uniwa.helpdesk.persistence;

import gr.uniwa.helpdesk.domain.AppUser;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AppUserRepository extends JpaRepository<AppUser, Long> {

    // Derived query: το Spring Data παράγει το JPQL από το όνομα της μεθόδου.
    Optional<AppUser> findByUsername(String username);
}
