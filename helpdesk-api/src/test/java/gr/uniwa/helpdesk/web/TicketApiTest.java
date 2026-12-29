package gr.uniwa.helpdesk.web;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.test.web.servlet.assertj.MvcTestResult;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration test: όλη η εφαρμογή (security, web, service, JPA, Flyway, H2) χωρίς πραγματικό δίκτυο.
 * Τα tokens εκδίδονται από το ίδιο το /api/auth/token με τους DevUsers.
 */
@SpringBootTest
@AutoConfigureMockMvc
class TicketApiTest {

    @Autowired MockMvcTester mvc;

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
                .content("{\"title\":\"Τίτλος\",\"description\":\"Περιγραφή\",\"priority\":\"LOW\"}"))
                .hasStatus(HttpStatus.CREATED)
                .satisfies(r -> assertThat(r.getResponse().getHeader("Location"))
                        .matches("http://localhost/api/tickets/HD-\\d{4}-\\d{6}"))
                .bodyJson().extractingPath("$.status").isEqualTo("OPEN");
    }

    @Test
    void invalidBodyIs400WithFieldErrors() {
        assertThat(mvc.post().uri("/api/tickets").header("Authorization", login("maria"))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"title\":\"\",\"description\":\"x\"}"))
                .hasStatus(HttpStatus.BAD_REQUEST)
                .hasContentType(MediaType.APPLICATION_PROBLEM_JSON)
                .bodyJson()
                .hasPathSatisfying("$.code", v -> v.assertThat().isEqualTo("VALIDATION_FAILED"))
                .hasPathSatisfying("$.errors", v -> v.assertThat().asArray().hasSize(2));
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
