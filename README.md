# Helpdesk — repository επίδειξης

Το Helpdesk είναι το κοινό παράδειγμα του μαθήματος «Σχεδιασμός και Ανάπτυξη Πληροφοριακών Συστημάτων» (ΠΑΔΑ) και του βιβλίου «Πληροφοριακά Συστήματα στην Πράξη». Εδώ βρίσκονται, όπως θα τα παρέδιδε μια ομάδα, όλα τα παραδοτέα Π1–Π8, το backlog και μέρος του κώδικα. Τι υλοποιεί ο κώδικας και τι όχι το δείχνει ο πίνακας στο [Π6](docs/d6-api/README.md).

**Γράφετε την εργασία του εξαμήνου;** Ξεκινήστε από το **[docs/README.md](docs/README.md)**: ποιος φάκελος απαντά σε κάθε παραδοτέο, πώς το μεταφέρετε στο δικό σας σύστημα, και με ποιο εργαλείο ανοίγει κάθε αρχείο.

## Αφετηρία: οι απαιτήσεις

Όλα τα παραδοτέα απαντούν σε ένα έγγραφο, την [προδιαγραφή απαιτήσεων](docs/helpdesk-requirements.md). Διαβάστε πρώτα αυτήν:

| Τι | Κωδικοί | Πού |
|---|---|---|
| Λειτουργικές απαιτήσεις: τι κάνει το σύστημα | `FR-…` | [§4](docs/helpdesk-requirements.md#4-λειτουργικές-απαιτήσεις) |
| Κύκλος ζωής του ticket και επιχειρησιακοί κανόνες | `BR-…` | [§5](docs/helpdesk-requirements.md#5-κύκλος-ζωής-ticket) και [§6](docs/helpdesk-requirements.md#6-πολιτική-sla-και-κλιμάκωση) |
| Μη λειτουργικές απαιτήσεις: πόσο καλά το κάνει, και πώς ελέγχεται | `NFR-…` | [§8](docs/helpdesk-requirements.md#8-μη-λειτουργικές-απαιτήσεις) |

Τους ίδιους κωδικούς θα τους βρείτε στα παραδοτέα, από το backlog ως τα tests. Εδώ είναι η έκδοση 2.14, του βιβλίου, ενώ στο eclass υπάρχει η 1.5: δείτε τον [οδηγό](docs/README.md).

## Παραδοτέα

| | Παραδοτέο | | Παραδοτέο |
|---|---|---|---|
| **Π1** | [Χρονοδιάγραμμα R1](docs/d1-plan/README.md) | **Π5** | [Οθόνες](docs/d5-ui/README.md) |
| **Π2** | [Backlog και Sprint 1](docs/d2-backlog/README.md) | **Π6** | [REST API](docs/d6-api/README.md) |
| **Π3** | [Αρχιτεκτονική](docs/architecture/README.md) και [ADRs](docs/adr/README.md) | **Π7** | [Tests σε κείμενο](docs/d7-tests/README.md) |
| **Π4** | [BPMN](docs/d4-bpmn/README.md) | **Π8** | [Αίτημα αλλαγής](docs/d8-change/README.md) |

Το repository της ομάδας σας είναι **private** και έχει μόνο το δικό σας σύστημα. Αυτό εδώ είναι δημόσιο, επειδή είναι παράδειγμα.

## Backlog και GitHub Project

- **Project:** https://github.com/users/tsadimas-wa/projects/2
- **Sprint Goal του Sprint 1:** *«Ο πελάτης συνδέεται, ανοίγει ticket και βλέπει την κατάστασή του· ο agent το αναλαμβάνει από την ουρά.»*
- **Definition of Done / Ready:** [docs/definition-of-done.md](docs/definition-of-done.md)
- Η story N της §10 είναι το issue #N, για τις 14 stories της πρώτης έκδοσης. Το epic 7 έχει τις 7a–7d ως sub-issues.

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
