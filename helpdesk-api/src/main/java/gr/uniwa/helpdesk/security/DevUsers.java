package gr.uniwa.helpdesk.security;

import gr.uniwa.helpdesk.domain.AppUser;
import gr.uniwa.helpdesk.domain.Role;
import gr.uniwa.helpdesk.persistence.AppUserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/** Δοκιμαστικοί χρήστες (password: "password"). Δεν φορτώνεται στο profile prod. */
@Component
@Profile("!prod")
public class DevUsers implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DevUsers.class);

    private final AppUserRepository users;
    private final PasswordEncoder encoder;

    public DevUsers(AppUserRepository users, PasswordEncoder encoder) {
        this.users = users;
        this.encoder = encoder;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (users.count() > 0) {
            return;
        }
        String hash = encoder.encode("password");
        users.save(new AppUser("maria", "Μαρία Παπαδοπούλου", hash, Role.CUSTOMER));
        users.save(new AppUser("nikos", "Νίκος Γεωργίου", hash, Role.CUSTOMER));
        users.save(new AppUser("eleni", "Ελένη Αντωνίου", hash, Role.AGENT));
        log.warn("Δημιουργήθηκαν δοκιμαστικοί χρήστες maria, nikos (CUSTOMER), eleni (AGENT) με password 'password'");
    }
}
