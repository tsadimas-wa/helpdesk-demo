# Το Helpdesk σε SysML v2

**Δεν είναι παραδοτέο της εργασίας.** Είναι το μοντέλο του Παραρτήματος Δ του βιβλίου, για όποιον θέλει να δει πώς γράφεται το ίδιο σύστημα σε άλλη γλώσσα. Για το Helpdesk αρκούν η UML και το C4.

Το [`helpdesk.sysml`](helpdesk.sysml) περιγράφει ένα μέρος του συστήματος:

| Τι | Στο αρχείο | Συγκρίνετε με |
|---|---|---|
| Η παραγωγή: μέρη, θύρες, συνδέσεις | `Production` | [Π3, αρχιτεκτονική](../architecture/README.md) |
| Ο κύκλος ζωής του ticket | `TicketStates` | [Π7, state machine](../d7-tests/README.md) και [προδιαγραφή §5.2](../helpdesk-requirements.md#52-επιτρεπτές-μεταβάσεις) |
| Η `NFR-04` ως περιορισμός που υπολογίζεται | `Availability` | [προδιαγραφή §8](../helpdesk-requirements.md#8-μη-λειτουργικές-απαιτήσεις) |

Οι τιμές διαθεσιμότητας είναι υποθέσεις του παραδείγματος, όχι μετρήσεις.

## Πώς το ανοίγετε

Είναι απλό κείμενο και διαβάζεται σε οποιονδήποτε editor. Για να το εκτελέσετε χρειάζεστε το Jupyter με τον kernel της SysML:

```bash
git clone https://github.com/tsadimas-wa/SysML.git
cd SysML
cp template.env .env
docker compose up -d --build       # η πρώτη φορά κρατά μερικά λεπτά
```

Ανοίγετε το <http://localhost:8888>, φτιάχνετε notebook με kernel **SysML** και βάζετε όλο το αρχείο σε ένα κελί. Αν τυπώσει `Package Helpdesk`, διαβάστηκε. Μετά, σε δικό της κελί η καθεμία:

```text
%viz --view=interconnection Helpdesk::Production
%viz --view=state Helpdesk::TicketStates
%eval --target=Helpdesk planned.uptime
```

Το μοντέλο ελέγχθηκε με τον kernel 0.62.0. Ένα μοντέλο που φορτώνει δεν είναι απαραίτητα σωστό: ο kernel δεν ελέγχει, για παράδειγμα, αν συνδέσατε θύρα HTTP με θύρα SQL.
