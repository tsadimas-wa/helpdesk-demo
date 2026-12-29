# Architecture Decision Records — Helpdesk

Οι αρχιτεκτονικές αποφάσεις του case study, όπως τις παίρνει το βιβλίο «Πληροφοριακά Συστήματα στην Πράξη» στα Κεφάλαια 11, 12, 14, 17 και 18. Κάθε αρχείο καταγράφει **μία** απόφαση με τη δομή του Nygard: Κατάσταση, Πλαίσιο, Απόφαση, Συνέπειες (**+** και **−**), Εναλλακτικές.

| # | Απόφαση | Κύριες απαιτήσεις |
|---|---|---|
| [ADR-001](0001-modular-monolith.md) | Modular monolith με χωριστό Notification Worker | NFR-01, NFR-03, FR-60/61, C-02 |
| [ADR-002](0002-async-email-queue.md) | Ασύγχρονη αποστολή email με ουρά (RabbitMQ και outbox) | NFR-01, NFR-06, FR-30–33, C-02 |
| [ADR-003](0003-utc-timestamps.md) | Αποθήκευση χρόνου σε UTC (ISO 8601) | FR-40–42, FR-61 |
| [ADR-004](0004-event-carried-state-transfer.md) | Events με όλα τα απαραίτητα δεδομένα | NFR-06 |
| [ADR-005](0005-topic-exchange-routing.md) | Topic exchange και μία ουρά ανά καταναλωτή | FR-30–32, FR-40–42, FR-50 |
| [ADR-006](0006-idempotent-consumer.md) | At-least-once, idempotent consumer και DLQ | NFR-06 |
| [ADR-007](0007-idempotency-key.md) | Idempotency key στη δημιουργία ticket | FR-10, FR-16, IF-02 |
| [ADR-008](0008-failure-tactics.md) | Timeout, retry, circuit breaker, bulkhead, fallback | NFR-01, NFR-04, FR-50, FR-51 |
| [ADR-009](0009-sync-vs-async.md) | Σύγχρονη ή ασύγχρονη επικοινωνία ανά αλληλεπίδραση | NFR-01, FR-21, BR-04 |
| [ADR-010](0010-no-event-sourcing-cqrs.md) | Όχι event sourcing ή CQRS ως βασική αρχιτεκτονική | FR-60/61, FR-50 |
| [ADR-011](0011-traefik-reverse-proxy.md) | Traefik ως reverse proxy και load balancer, χωρίς API gateway | NFR-04, FR-16, IF-02 |
| [ADR-012](0012-stateless-horizontal-scaling.md) | Stateless API με οριζόντια κλιμάκωση | NFR-04, NFR-05, IF-04 |
| [ADR-013](0013-containers-managed-cloud-eu.md) | Containers και managed cloud σε EU region | NFR-16, NFR-10, C-01 |
| [ADR-014](0014-architecture-docs-as-code.md) | Τεκμηρίωση αρχιτεκτονικής ως κώδικας (LikeC4, PlantUML) | — |
| [ADR-015](0015-transitions-as-actions.md) | Οι μεταβάσεις κατάστασης ως ενέργειες του API | §5.2, FR-21, FR-22, BR-03, BR-04 |
| [ADR-016](0016-problem-details-errors.md) | Σφάλματα του API σε μορφή Problem Details (RFC 9457) | §5.2, BR-02, BR-03, IF-02, C-04 |
| [ADR-017](0017-sla-escalation-camunda.md) | Η κλιμάκωση SLA ως διεργασία BPMN στο Camunda 8· το αυτόματο κλείσιμο μένει περιοδική εργασία | BR-10–13, FR-40–42, FR-34, §5.2 |
| [ADR-018](0018-rolling-deploy-expand-contract.md) | Rolling εγκατάσταση με migrations συμβατά με την προηγούμενη έκδοση (expand και contract) | NFR-04, NFR-05, ADR-012 |
| [ADR-019](0019-anonymization-erasure-register.md) | Ανωνυμοποίηση αντί για διαγραφή, με μητρώο διαγραφών εκτός βάσης | FR-62, FR-63, FR-61, NFR-21, ADR-004 |

*Για το **Π3** της εργασίας ζητούνται **τουλάχιστον τρία** ADRs, υποχρεωτικά για δομή και επικοινωνία, και ένα τρίτο της επιλογής σας. Στο helpdesk αυτά είναι τα ADR-001, ADR-002 και ADR-013 (βλ. [υπόδειγμα Π3](../architecture/README.md)). Τα υπόλοιπα αφορούν επόμενα κεφάλαια· τα ADR-015 και ADR-016 είναι του Κεφαλαίου 14 (σχεδίαση του API, Π6), το ADR-017 του Κεφαλαίου 12 (εκτέλεση της κλιμάκωσης SLA), το ADR-018 του Κεφαλαίου 17 (εγκατάσταση χωρίς διακοπή), και το ADR-019 του Κεφαλαίου 18 (αίτημα διαγραφής, Π8).*

**Κανόνες:**
- Ένα ADR = **μία** απόφαση. Μετά την αποδοχή **δεν διορθώνεται**: αν αλλάξει η απόφαση, γράφεται **νέο** ADR, και το παλιό γίνεται *Superseded by ADR-…*.
- Κάθε επιχείρημα παραπέμπει σε **κωδικό απαίτησης** της [προδιαγραφής](../helpdesk-requirements.md).
- Οι **αρνητικές** συνέπειες είναι υποχρεωτικές.
- Νέο ADR περνά από **Pull Request και review**, όπως ο κώδικας.

**Πρότυπο για νέο ADR:**

```markdown
# ADR-NNN: <η απόφαση σε μία φράση>

## Κατάσταση
Proposed | Accepted | Deprecated | Superseded by ADR-NNN — <ημερομηνία ή sprint>

## Πλαίσιο
<το πρόβλημα και οι δυνάμεις, με κωδικούς απαιτήσεων>

## Απόφαση
<τι κάνουμε, σε ενεργητική φωνή, συγκεκριμένα>

## Συνέπειες
- + <τι κερδίζουμε>
- − <τι χάνουμε>

## Εναλλακτικές
- <τι εξετάστηκε και γιατί απορρίφθηκε>
```
