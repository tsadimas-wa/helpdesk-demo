# ADR-013: Containers και managed υπηρεσίες cloud σε EU region

## Κατάσταση
Accepted (Sprint 0)

## Πλαίσιο
- Κάθε υπηρεσία σε container, και όλο το σύστημα σηκώνεται τοπικά με **μία εντολή** (NFR-16).
- Φιλοξενία σε cloud με κέντρο δεδομένων **εντός ΕΕ** (C-01, λόγω GDPR, NFR-10).
- Μία ομάδα 5 ατόμων χωρίς ομάδα λειτουργίας (ADR-001).
- Το ίδιο σύστημα πρέπει να τρέχει **ίδια** στο laptop, στο CI και στην παραγωγή.

## Απόφαση
- **Τοπικά και στο CI:** ένα `compose.yaml` με services `api`, `worker`, `db` (`postgres:17`), `broker` (`rabbitmq:4-management`) και `mail` (`axllent/mailpit`), που αντιστοιχεί ένα-προς-ένα με το deployment diagram. Κριτήριο: σε καθαρό μηχάνημα, `git clone` και `docker compose up` δίνουν λειτουργικό σύστημα.
- **Παραγωγή**, σε **EU region**: τα containers του API και του worker τρέχουν σε **2 app nodes** του παρόχου (VMs, ή nodes μιας managed υπηρεσίας containers), πίσω από τον Traefik (ADR-011)· **managed PostgreSQL** με standby replica· RabbitMQ σε cluster 3 κόμβων με quorum queues. Το UML Deployment της παραγωγής δείχνει ακριβώς αυτή τη διάταξη.

## Συνέπειες
- \+ Ίδιο image παντού· τέλος στο «στο δικό μου μηχάνημα δουλεύει».
- \+ Λιγότερη δουλειά λειτουργίας: backups, ενημερώσεις και failover της βάσης τα κάνει ο πάροχος.
- − Λιγότερος έλεγχος και εξάρτηση από τον πάροχο (lock-in).
- − Το `compose.yaml` και το deployment diagram πρέπει να αλλάζουν μαζί (ADR-014).

## Εναλλακτικές
- **Δικοί μας servers ή VMs χωρίς containers:** περισσότερη δουλειά, και διαφορές ανάμεσα στα περιβάλλοντα.
- **Δικό μας Kubernetes cluster:** μεγάλο λειτουργικό κόστος για ένα API, έναν worker και δύο υποδομές. Τα app nodes μπορούν όμως να είναι nodes μιας **managed** υπηρεσίας Kubernetes του παρόχου, χωρίς να αλλάζει η απόφαση.
- **Έτοιμο helpdesk SaaS** («buy», Κεφάλαιο 1): εξετάστηκε στη σκοπιμότητα, εκτός αυτής της απόφασης.
