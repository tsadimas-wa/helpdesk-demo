package gr.uniwa.helpdesk;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import java.time.Clock;

/**
 * @SpringBootApplication = @Configuration + @EnableAutoConfiguration + @ComponentScan
 * (σαρώνει αυτό το package και τα υπο-packages του).
 */
@SpringBootApplication
public class HelpdeskApiApplication {

    public static void main(String[] args) {
        SpringApplication.run(HelpdeskApiApplication.class, args);
    }

    /** @Bean: δηλώνουμε bean για κλάση που δεν είναι δική μας (δεν μπορούμε να βάλουμε @Component). */
    @Bean
    Clock clock() {
        return Clock.systemUTC();
    }
}
