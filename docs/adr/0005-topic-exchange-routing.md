# ADR-005: Δρομολόγηση events με topic exchange και μία ουρά ανά καταναλωτή

## Κατάσταση
Accepted (Sprint 1)

## Πλαίσιο
- Τα ίδια events (ADR-004) τα χρειάζονται διαφορετικοί καταναλωτές, ο καθένας μόνο ένα μέρος τους.
- Οι ειδοποιήσεις δεν πρέπει να στέλνονται για **εσωτερικά** σχόλια.
- Νέοι καταναλωτές θα προστεθούν στα R2 (SLA) και R3 (Reporting).

## Απόφαση
- Το API δημοσιεύει σε ένα **topic exchange** του RabbitMQ, το `helpdesk.events`.
- Κάθε event έχει **routing key**: `ticket.created`, `ticket.status.changed`, `ticket.assigned`, `comment.public`, `comment.internal`.
- Κάθε καταναλωτής έχει **δική του ουρά**, με bindings:

  | Ουρά | Bindings | Καταναλωτής | Release |
  |---|---|---|---|
  | `q.notifications` | `ticket.#`, `comment.public` | Notification Worker | R1 |
  | `q.sla` | `ticket.created`, `ticket.status.*` | Camunda / SLA | R2 |
  | `q.reporting` | `#` | Reporting | R3 |

## Συνέπειες
- \+ Χαλαρή σύζευξη: νέος καταναλωτής = νέα ουρά με bindings, χωρίς αλλαγή στο API.
- \+ Κάθε καταναλωτής παίρνει **δικό του αντίγραφο** και δουλεύει με τον δικό του ρυθμό· αν είναι κάτω, τα μηνύματα περιμένουν στην ουρά του.
- − Τα wildcards θέλουν προσοχή: το `*` ταιριάζει **ακριβώς μία** λέξη, το `#` **καμία ή περισσότερες**. Το `ticket.*` **δεν** πιάνει το `ticket.status.changed`.
- − Ο κατάλογος των routing keys πρέπει να τεκμηριώνεται και να μένει σταθερός.

## Εναλλακτικές
- **Μία κοινή ουρά για όλους:** ένα μήνυμα θα το έπαιρνε μόνο ένας καταναλωτής.
- **Fanout exchange:** κάθε ουρά θα έπαιρνε όλα τα events και θα φιλτράριζε μόνη της.
