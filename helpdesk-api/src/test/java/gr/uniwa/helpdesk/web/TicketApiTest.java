package gr.uniwa.helpdesk.web;

import gr.uniwa.helpdesk.domain.AppUser;
import gr.uniwa.helpdesk.domain.Role;
import gr.uniwa.helpdesk.persistence.AppUserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.test.web.servlet.assertj.MvcTestResult;

import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.params.provider.Arguments.arguments;

/**
 * Integration test: όλη η εφαρμογή (security, web, service, JPA, Flyway, H2) χωρίς πραγματικό δίκτυο.
 * Τα tokens εκδίδονται από το ίδιο το /api/auth/token με τους DevUsers.
 */
@SpringBootTest
@AutoConfigureMockMvc
class TicketApiTest {

    @Autowired MockMvcTester mvc;
    @Autowired AppUserRepository users;
    @Autowired PasswordEncoder encoder;

    private String login(String username) {
        MvcTestResult r = mvc.post().uri("/api/auth/token")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"username": "%s", "password": "password"}""".formatted(username))
                .exchange();
        assertThat(r).hasStatusOk();
        return "Bearer " + JsonPathHelper.read(r, "$.accessToken");
    }

    private String createTicket(String token) {
        MvcTestResult r = mvc.post().uri("/api/tickets")
                .header("Authorization", token)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"title": "Δεν φορτώνει το portal", "description": "Λευκή σελίδα", "priority": "HIGH"}""")
                .exchange();
        assertThat(r).hasStatus(HttpStatus.CREATED);
        return JsonPathHelper.read(r, "$.number");
    }

    @Test
    void withoutTokenIs401() {
        assertThat(mvc.get().uri("/api/tickets")).hasStatus(HttpStatus.UNAUTHORIZED);
    }

    @Test
    void wrongPasswordIs401WithProblemDetail() {
        assertThat(mvc.post().uri("/api/auth/token").contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"maria\",\"password\":\"wrong\"}"))
                .hasStatus(HttpStatus.UNAUTHORIZED)
                .bodyJson().extractingPath("$.code").isEqualTo("UNAUTHORIZED");
    }

    @Test
    void customerCreatesTicket() {
        String maria = login("maria");
        assertThat(mvc.post().uri("/api/tickets").header("Authorization", maria)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"title\":\"Τίτλος\",\"description\":\"Μια περιγραφή\",\"priority\":\"LOW\"}"))
                .hasStatus(HttpStatus.CREATED)
                .satisfies(r -> assertThat(r.getResponse().getHeader("Location"))
                        .matches("http://localhost/api/tickets/HD-\\d{4}-\\d{5}"))
                .bodyJson().extractingPath("$.status").isEqualTo("OPEN");
    }

    @Test
    void invalidBodyIs400WithFieldErrors() {
        assertThat(mvc.post().uri("/api/tickets").header("Authorization", login("maria"))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"title\":\"\",\"description\":\"Λευκή σελίδα\"}"))
                .hasStatus(HttpStatus.BAD_REQUEST)
                .hasContentType(MediaType.APPLICATION_PROBLEM_JSON)
                .bodyJson()
                .hasPathSatisfying("$.code", v -> v.assertThat().isEqualTo("VALIDATION_FAILED"))
                .hasPathSatisfying("$.errors", v -> v.assertThat().asArray().hasSize(2));
    }

    /** FR-10: strip πριν από τον έλεγχο, μήκος σε χαρακτήρες Unicode (το emoji είναι ένας, όχι δύο). */
    @ParameterizedTest
    @MethodSource("lengths")
    void titleAndDescriptionLengths(String title, String description, HttpStatus expected) {
        assertThat(mvc.post().uri("/api/tickets").header("Authorization", login("maria"))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"title\":\"%s\",\"description\":\"%s\",\"priority\":\"LOW\"}".formatted(title, description)))
                .hasStatus(expected);
    }

    static Stream<Arguments> lengths() {
        String ok = "Λευκή σελίδα";
        return Stream.of(
                arguments("VPN?", ok, HttpStatus.BAD_REQUEST),
                arguments("Wi-Fi", ok, HttpStatus.CREATED),
                arguments("α".repeat(119) + "😀", ok, HttpStatus.CREATED),
                arguments("α".repeat(121), ok, HttpStatus.BAD_REQUEST),
                arguments("     ", ok, HttpStatus.BAD_REQUEST),
                arguments("  VPN  ", ok, HttpStatus.BAD_REQUEST),
                arguments(ok, "α".repeat(9), HttpStatus.BAD_REQUEST),
                arguments(ok, "α".repeat(10), HttpStatus.CREATED),
                arguments(ok, "α".repeat(5000), HttpStatus.CREATED),
                arguments(ok, "α".repeat(5001), HttpStatus.BAD_REQUEST));
    }

    @Test
    void anotherAgentCanResolve() {
        if (users.findByUsername("petros").isEmpty()) {
            users.save(new AppUser("petros", "Πέτρος", encoder.encode("password"), Role.AGENT));
        }
        String number = createTicket(login("maria"));
        mvc.post().uri("/api/tickets/{n}/claim", number).header("Authorization", login("eleni")).exchange();

        assertThat(mvc.post().uri("/api/tickets/{n}/resolve", number).header("Authorization", login("petros"))
                .contentType(MediaType.APPLICATION_JSON).content("{\"comment\":\"Έγινε reset\"}"))
                .hasStatusOk()
                .bodyJson().extractingPath("$.status").isEqualTo("RESOLVED");
    }

    @Test
    void agentClaimsThenSecondClaimIs409() {
        String number = createTicket(login("maria"));
        String eleni = login("eleni");

        assertThat(mvc.post().uri("/api/tickets/{n}/claim", number).header("Authorization", eleni))
                .hasStatusOk()
                .bodyJson().extractingPath("$.status").isEqualTo("IN_PROGRESS");

        assertThat(mvc.post().uri("/api/tickets/{n}/claim", number).header("Authorization", eleni))
                .hasStatus(HttpStatus.CONFLICT)
                .bodyJson().extractingPath("$.code").isEqualTo("ALREADY_CLAIMED");
    }

    @Test
    void customerCannotClaim403() {
        String maria = login("maria");
        String number = createTicket(maria);
        assertThat(mvc.post().uri("/api/tickets/{n}/claim", number).header("Authorization", maria))
                .hasStatus(HttpStatus.FORBIDDEN);
    }

    /** §2: ο admin δεν βλέπει και δεν χειρίζεται tickets. */
    @Test
    void adminNeitherHandlesNorSeesTickets() {
        if (users.findByUsername("admin").isEmpty()) {
            users.save(new AppUser("admin", "Διαχειριστής", encoder.encode("password"), Role.ADMIN));
        }
        String number = createTicket(login("maria"));
        String admin = login("admin");
        assertThat(mvc.post().uri("/api/tickets/{n}/claim", number).header("Authorization", admin))
                .hasStatus(HttpStatus.FORBIDDEN);
        assertThat(mvc.post().uri("/api/tickets/{n}/resolve", number).header("Authorization", admin)
                .contentType(MediaType.APPLICATION_JSON).content("{\"comment\":\"Έγινε reset\"}"))
                .hasStatus(HttpStatus.FORBIDDEN);
        assertThat(mvc.get().uri("/api/tickets/{n}", number).header("Authorization", admin))
                .hasStatus(HttpStatus.NOT_FOUND);
    }

    @Test
    void commentHasUpTo5000Characters() {
        String maria = login("maria");
        String number = createTicket(maria);
        for (var c : java.util.Map.of(5000, HttpStatus.CREATED, 5001, HttpStatus.BAD_REQUEST).entrySet()) {
            assertThat(mvc.post().uri("/api/tickets/{n}/comments", number).header("Authorization", maria)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("{\"body\":\"%s\",\"visibility\":\"PUBLIC\"}".formatted("α".repeat(c.getKey()))))
                    .hasStatus(c.getValue());
        }
    }

    @Test
    void otherCustomersTicketIs404NotForbidden() {
        String number = createTicket(login("maria"));
        assertThat(mvc.get().uri("/api/tickets/{n}", number).header("Authorization", login("nikos")))
                .hasStatus(HttpStatus.NOT_FOUND)
                .bodyJson().extractingPath("$.code").isEqualTo("NOT_FOUND");
    }

    @Test
    void resolveOpenTicketIs409InvalidTransition() {
        String number = createTicket(login("maria"));
        String eleni = login("eleni");
        mvc.post().uri("/api/tickets/{n}/claim", number).header("Authorization", eleni).exchange();
        // πρώτη επίλυση: OK
        assertThat(mvc.post().uri("/api/tickets/{n}/resolve", number).header("Authorization", eleni)
                .contentType(MediaType.APPLICATION_JSON).content("{\"comment\":\"Έγινε reset\"}"))
                .hasStatusOk();
        // δεύτερη: RESOLVED → RESOLVED δεν επιτρέπεται
        assertThat(mvc.post().uri("/api/tickets/{n}/resolve", number).header("Authorization", eleni)
                .contentType(MediaType.APPLICATION_JSON).content("{\"comment\":\"Ξανά\"}"))
                .hasStatus(HttpStatus.CONFLICT)
                .bodyJson().extractingPath("$.code").isEqualTo("INVALID_TRANSITION");
    }

    @Test
    void customerDoesNotSeeInternalComments() {
        String maria = login("maria");
        String number = createTicket(maria);
        String eleni = login("eleni");
        mvc.post().uri("/api/tickets/{n}/comments", number).header("Authorization", eleni)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"body\":\"Μάλλον θέμα DNS\",\"visibility\":\"INTERNAL\"}").exchange();
        mvc.post().uri("/api/tickets/{n}/comments", number).header("Authorization", eleni)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"body\":\"Το εξετάζουμε\",\"visibility\":\"PUBLIC\"}").exchange();

        assertThat(mvc.get().uri("/api/tickets/{n}/comments", number).header("Authorization", maria))
                .hasStatusOk()
                .bodyJson().extractingPath("$[*].body").asArray().containsExactly("Το εξετάζουμε");
        assertThat(mvc.get().uri("/api/tickets/{n}/comments", number).header("Authorization", eleni))
                .bodyJson().extractingPath("$").asArray().hasSize(2);
    }
}
