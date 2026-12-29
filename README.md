# Helpdesk — repository επίδειξης

Repository επίδειξης για το εργαστήριο της **Ενότητας 3** (Σχεδιασμός και Ανάπτυξη Πληροφοριακών Συστημάτων, ΠΑΔΑ).
Δημιουργήθηκε αυτόματα από το `case-study/tools/github_demo.py`.

- **Project:** https://github.com/users/tsadimas-wa/projects/2
- **Sprint Goal του Sprint 1:** *«Ο πελάτης συνδέεται, ανοίγει ticket και βλέπει την κατάστασή του· ο agent το αναλαμβάνει από την ουρά.»*
- **Definition of Done / Ready:** [docs/definition-of-done.md](docs/definition-of-done.md)
- Η story N της §10 είναι το issue #N. Το epic 7 έχει τις 7a–7d ως sub-issues.

## Κώδικας

| Φάκελος | Τι είναι |
|---|---|
| [`helpdesk-api/`](helpdesk-api/) | Το REST API (module Tickets): Spring Boot 4.2, Java 25, PostgreSQL, JWT |
| [`compose.yaml`](compose.yaml) | Το API και η βάση του, με μία εντολή |

```bash
docker compose up -d --build     # χρειάζεται μόνο Docker
docker compose down              # τα δεδομένα μένουν· με -v σβήνονται κι αυτά
```

Μετά ανοίγετε το <http://localhost:8080/swagger-ui.html>. Δοκιμαστικοί χρήστες, με κωδικό `password`: `maria` και `nikos` (πελάτες), `eleni` (agent).
Εκτέλεση χωρίς Docker, endpoints και δομή: [helpdesk-api/README.md](helpdesk-api/README.md).
