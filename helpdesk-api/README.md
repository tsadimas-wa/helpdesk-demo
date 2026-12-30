# helpdesk-api

Το παράδειγμα του Spring tutorial και του Παραρτήματος Γ του βιβλίου: ένα κομμάτι του REST API του helpdesk (module Tickets),
γραμμένο με **Spring Boot 4.2**, **Java 25**, Spring Data JPA (Hibernate 7), Flyway και Spring Security 7 (JWT).

## Εκτέλεση

| Εντολή | Τι κάνει |
|---|---|
| `./mvnw spring-boot:run` | Σηκώνει PostgreSQL 17 από το `compose.yaml` (χρειάζεται Docker) και ξεκινά στο `http://localhost:8080` |
| `./mvnw spring-boot:run -Dspring-boot.run.profiles=h2` | Χωρίς Docker: H2 στη μνήμη |
| `./mvnw test` | Unit, `@DataJpaTest` και integration tests (σε H2) |
| `./mvnw package` | Εκτελέσιμο `target/helpdesk-api-0.0.1-SNAPSHOT.jar` |
| `docker build -t helpdesk-api:0.1 .` | Image σε δύο στάδια· δεν χρειάζεται Java |
| `docker build -f Dockerfile.ci -t helpdesk-api:0.1 .` | Image από το jar που έχτισε το `package` |

- Swagger UI: `http://localhost:8080/swagger-ui.html` · OpenAPI: `http://localhost:8080/v3/api-docs`
- Δοκιμαστικοί χρήστες (εκτός profile `prod`), κωδικός `password`: `maria`, `nikos` (CUSTOMER), `eleni` (AGENT)

```bash
TOKEN=$(curl -s localhost:8080/api/auth/token -H 'Content-Type: application/json' \
          -d '{"username":"maria","password":"password"}' | jq -r .accessToken)
curl -i localhost:8080/api/tickets -H "Authorization: Bearer $TOKEN" -H 'Content-Type: application/json' \
     -d '{"title":"Δεν φορτώνει το portal","description":"Λευκή σελίδα","priority":"HIGH"}'
```

## Endpoints

| Μέθοδος | Path | Ρόλος | Σημείωση |
|---|---|---|---|
| POST | `/api/auth/token` | — | username/password → JWT |
| POST | `/api/tickets` | CUSTOMER | 201 + `Location` |
| GET | `/api/tickets?page=&size=&sort=` | όλοι | ο πελάτης βλέπει μόνο τα δικά του |
| GET | `/api/tickets/{number}` | όλοι | 404 αν δεν επιτρέπεται να το δει |
| POST | `/api/tickets/{number}/claim` | AGENT | 409 `ALREADY_CLAIMED` / `INVALID_TRANSITION` |
| POST | `/api/tickets/{number}/resolve` | AGENT | σώμα `{"comment": "..."}` |
| POST | `/api/tickets/{number}/confirm` | CUSTOMER (ο κάτοχος) | RESOLVED → CLOSED |
| GET/POST | `/api/tickets/{number}/comments` | όλοι | `INTERNAL` μόνο για agents |

Σφάλματα: `application/problem+json` (RFC 9457) με πεδίο `code` (ADR-016).

## Δομή

```text
src/main/java/gr/uniwa/helpdesk/
├── web/          controllers, DTOs (records), ProblemHandler
├── service/      TicketService (@Transactional), AccessPolicy, CurrentUser
├── domain/       Ticket, Comment, AppUser, TicketStatus (state machine)
├── persistence/  Spring Data repositories
├── security/     SecurityFilterChain, JWT, UserDetailsService, DevUsers
└── notify/       TicketNotifier (log / email, επιλογή με property)
src/main/resources/
├── application.yaml, application-h2.yaml, application-prod.yaml
└── db/migration/V1__init.sql, V2__description_5000.sql, V3__comment_5000.sql
```

Για παραγωγή (`SPRING_PROFILES_ACTIVE=prod`): `DB_URL`, `DB_USER`, `DB_PASSWORD`, `HELPDESK_JWT_SECRET` (≥ 32 bytes).
