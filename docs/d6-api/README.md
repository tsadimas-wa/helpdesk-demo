# Π6 — REST API και σχεδίαση του Helpdesk: υπόδειγμα παράδοσης

> **Υπόδειγμα.** Ο φάκελος δείχνει ένα ολοκληρωμένο Π6 για το Helpdesk, με τα κριτήρια αποδοχής του στον πρώτο πίνακα. Για το δικό σας σύστημα κρατάτε τη **δομή** και αλλάζετε το **περιεχόμενο**. Συνεχίζει τα [Π3](../architecture/README.md) (components και ADRs), [Π4](../d4-bpmn/README.md) (user tasks) και [Π5](../d5-ui/README.md) (οθόνες και κουμπιά): κάθε ενέργεια εκεί γίνεται **endpoint** και **μέθοδος** εδώ. Το **γιατί** είναι στα Κεφάλαια 14 και 15 του βιβλίου και στη διάλεξη της Ενότητας 7.

## Αντιστοίχιση με τα κριτήρια αποδοχής

| Κριτήριο του Π6 (§11.2) | Ενότητα |
|---|---|
| OpenAPI 3 της υπηρεσίας tickets (component του Π3) που περνά validation | [4](#4-το-openapi), [5](#5-έλεγχος-του-openapi) |
| Endpoints για δημιουργία, λίστα, λεπτομέρεια, αλλαγή κατάστασης, ανάθεση, σχόλια | [2](#2-από-το-π4-και-το-π5-στα-endpoints), [4](#4-το-openapi) |
| Κωδικοί σφάλματος (π.χ. 409) και παράδειγμα request/response σε κάθε endpoint | [3](#3-κανόνες-σχεδίασης-του-api), [4](#4-το-openapi) |
| Κάθε ενέργεια του Π4 που αλλάζει κατάσταση → endpoint· οι οθόνες του Π5 καλούν αυτά τα endpoints | [2](#2-από-το-π4-και-το-π5-στα-endpoints) |
| UML class diagram σχεδίασης | [6](#6-class-diagram-σχεδίασης) |
| ≥ 2 sequence diagrams: δημιουργία ticket με email· αλλαγή κατάστασης | [7](#7-sequence-diagrams) |
| `docs/d6-api/` · Pull Request με review · git tag `d6` | [1](#1-περιεχόμενα-του-docsd6-api), [12](#12-pull-request-και-tag) |
| *Προαιρετικά:* mock server από το OpenAPI (π.χ. Prism) | [9](#9-mock-server-και-δοκιμές-προαιρετικό) |
| *Bonus 10%:* υλοποίηση στο `src/`, που ακολουθεί το OpenAPI, με `src/README.md` | [10](#10-υλοποίηση-bonus) |

**Συνιστώνται** (Ενότητα 7): λίστα συνέπειας ([8](#8-συνέπεια-ανάμεσα-στα-παραδοτέα)), ADR για κάθε νέα απόφαση σχεδίασης ([3](#3-κανόνες-σχεδίασης-του-api)), lint του OpenAPI στο CI ([5](#5-έλεγχος-του-openapi)).

---

## 1. Περιεχόμενα του `docs/d6-api/`

```
docs/d6-api/
├── README.md                     ← αυτό το έγγραφο: ενότητες 2–11
├── openapi.yaml                  ← η σύμβαση (OpenAPI 3.0.3)
└── uml/                          ← κάθε .puml με το .svg του
    ├── class-design.puml         ← class diagram σχεδίασης (ενότητα 6)
    ├── seq-create.puml           ← δημιουργία ticket με email (ενότητα 7)· δύο σελίδες, άρα δύο .svg
    ├── seq-resolve.puml          ← αλλαγή κατάστασης (ενότητα 7)
    ├── seq-claim.puml            ← προαιρετικό: ταυτόχρονη ανάληψη
    └── seq-anonymize.puml        ← προστέθηκε με το Π8: ανωνυμοποίηση χρήστη
helpdesk-api/                     ← η υλοποίηση· στη δική σας παράδοση: src/ (ενότητα 10)
```

Οι εικόνες βγαίνουν από τα `.puml` με PlantUML (επέκταση του VS Code, ή `docker run --rm -v "$PWD/docs/d6-api/uml:/w" plantuml/plantuml -tsvg "/w/*.puml"`). Τα ADR-015 και ADR-016 είναι στο [`docs/adr/`](../adr/README.md).

**Τι πρέπει να έχει το `README.md`:**

| Ενότητα | Περιεχόμενο | Υποχρεωτικό |
|---|---|---|
| Από το Π4 και το Π5 στα endpoints | Πίνακας: user task / κουμπί → endpoint → κωδικοί FR | Ναι |
| Κανόνες σχεδίασης | Πόροι, μεταβάσεις, κωδικοί κατάστασης, σφάλματα, σελίδες, ασφάλεια, έκδοση | Ναι |
| OpenAPI | Σύνοψη των endpoints και σύνδεσμος στο `openapi.yaml` | Ναι |
| Έλεγχος | Με ποιο εργαλείο, ποια εντολή, ποιο αποτέλεσμα | Ναι |
| Class diagram | Εικόνα και πού ζει κάθε κανόνας | Ναι |
| Sequence diagrams | ≥ 2 εικόνες, με το τι δείχνει η καθεμία | Ναι |
| Συνέπεια | Λίστα ελέγχου ανάμεσα σε Π3, Π4, Π5, Π6 | Συνιστάται |
| Mock server, Bruno | Πώς τρέχει, παραδείγματα κλήσεων | Προαιρετικό |
| Υλοποίηση | Σύνδεσμος στο `src/README.md` και τι υλοποιήθηκε | Bonus |
| AI | Τι παρήχθη με AI και πώς ελέγχθηκε | Αν χρησιμοποιήθηκε |

## 2. Από το Π4 και το Π5 στα endpoints

### 2.1 Πώς βγαίνει ο πίνακας (και ο δικός σας)

Ο πίνακας της §2.2 **δεν** σχεδιάζεται από το μηδέν: προκύπτει από όσα έχετε ήδη. Χρειάζεστε τρία πράγματα:
- την **κύρια οντότητα** και τα πεδία της (προδιαγραφή, §7.1 στο Helpdesk)
- τον **κύκλο ζωής** της: καταστάσεις και μεταβάσεις (Π4, και ο πίνακας μεταβάσεων της προδιαγραφής)
- τις **οθόνες και τα κουμπιά** (Π5)

Παρακάτω, `/{πόροι}` είναι η κύρια οντότητα στον πληθυντικό, `{id}` το δημόσιο αναγνωριστικό της, και `{ενέργεια}` ένα ρήμα.

**Βήμα 1. Πόροι.** Η κύρια οντότητα δίνει **δύο** διευθύνσεις: τη συλλογή `/{πόροι}` και ένα στοιχείο `/{πόροι}/{id}`. Ως `{id}` βάλτε ό,τι βλέπει ο χρήστης (αριθμό, κωδικό), όχι το id της βάσης.
*Helpdesk:* `/tickets`, `/tickets/{number}` με `number` = `HD-2026-00042`.

**Βήμα 2. Δημιουργία.** `POST /{πόροι}`, με απάντηση `201 Created` και κεφαλίδα `Location` προς το νέο στοιχείο. Αν ένα διπλό αίτημα θα έφτιαχνε διπλή εγγραφή (διπλό κλικ, κόψιμο δικτύου, εξωτερικό σύστημα που ξαναστέλνει), προσθέστε `Idempotency-Key`.
*Helpdesk:* `POST /tickets` (ADR-007).

**Βήμα 3. Αναγνώσεις.** Για κάθε οθόνη του Π5 που **δείχνει** δεδομένα: λίστα → `GET /{πόροι}`, λεπτομέρεια → `GET /{πόροι}/{id}`. Διαφορετικές λίστες του ίδιου πόρου (π.χ. «τα δικά μου», «ουρά της ομάδας») είναι το **ίδιο** endpoint με άλλα **φίλτρα στο query**, όχι νέα endpoints.
*Helpdesk:* «Τα tickets μου» και «Ουρά ομάδας» είναι και τα δύο `GET /tickets`, με άλλα φίλτρα.

**Βήμα 4. Μεταβάσεις.** Πάρτε το state machine. Για **κάθε βέλος**, ρωτήστε: ποιος το προκαλεί;
- **Ένας χρήστης** (κουμπί στο Π5, user task στο Π4) → `POST /{πόροι}/{id}/{ενέργεια}`. Το ρήμα είναι το ίδιο με του κουμπιού και του user task, σε kebab-case. Στο σώμα μπαίνει **μόνο** ό,τι χρειάζεται η ενέργεια (π.χ. ένα υποχρεωτικό σχόλιο), **ποτέ** η νέα κατάσταση.
- **Ο χρόνος** (`after(…)`, timer στο BPMN) → **κανένα** endpoint. Τη μετάβαση την κάνει μια περιοδική εργασία του server. Γράψτε την κάτω από τον πίνακα, για να φαίνεται ότι δεν ξεχάστηκε.
- **Μια άλλη ενέργεια, έμμεσα** → κανένα δικό της endpoint: την κάνει το endpoint εκείνης της ενέργειας.

*Helpdesk:* «Επίλυση» → `POST /tickets/{number}/resolve` με `{comment}` · Pending → Closed μετά από 14 ημέρες → χωρίς endpoint · Pending → In Progress γίνεται όταν απαντά ο πελάτης, μέσα στο `POST …/comments`.

**Βήμα 5. Αλλαγές πεδίων.** Ό,τι αλλάζει ένα πεδίο **χωρίς** να αλλάζει την κατάσταση → `PATCH /{πόροι}/{id}`, μόνο με τα πεδία που επιτρέπεται να αλλάξουν.
*Helpdesk:* αλλαγή προτεραιότητας → `PATCH /tickets/{number}` με `priority` και `reason`.

**Βήμα 6. Εξαρτημένες οντότητες.** Ό,τι υπάρχει **μόνο μέσα** στην κύρια οντότητα (σχόλια, ιστορικό, συνημμένα) → υπο-πόρος `/{πόροι}/{id}/{υποπόροι}`, με `GET` για λίστα και `POST` για προσθήκη. Ό,τι υπάρχει **και μόνο του** (χρήστες, ομάδες) → δικός του πόρος. Το πολύ δύο επίπεδα.
*Helpdesk:* `/tickets/{number}/comments`, `/tickets/{number}/events`.

**Αποφάσεις που συχνά μπερδεύουν:**

| Ερώτηση | Ναι | Όχι |
|---|---|---|
| Η ενέργεια αλλάζει την **κατάσταση**; | `POST …/{ενέργεια}` (βήμα 4) | `PATCH` (βήμα 5) |
| Η οντότητα υπάρχει **χωρίς** τον γονέα; | δικός της πόρος | υπο-πόρος (βήμα 6) |
| Η τιμή **ταυτοποιεί** έναν πόρο; | στο **path** (`/{id}`) | στο **query** (φίλτρα, ταξινόμηση, σελίδα) |
| Η προδιαγραφή λέει **διαγραφή**; | `DELETE` | Συνήθως **όχι** `DELETE`: ό,τι έχει ιστορικό **ακυρώνεται** (μετάβαση, π.χ. `…/cancel`) |
| Χρειάζεται `PUT`; | Σπάνια | Το `PUT` αντικαθιστά **όλο** τον πόρο, μαζί με την κατάσταση, και παρακάμπτει τους κανόνες του κύκλου ζωής |

**Κωδικοί σφάλματος ανά endpoint.** Για κάθε endpoint περάστε τις ερωτήσεις με τη σειρά ελέγχου της §3:

| Ερώτηση για το endpoint | Αν ναι, δηλώνετε |
|---|---|
| Χρειάζεται ταυτοποίηση; (σχεδόν πάντα) | `401` |
| Έχει σώμα, ή παραμέτρους με όρια ή μορφή (και το `{id}`); | `400` |
| Έχει `{id}` στο path; | `404` |
| Επιτρέπεται μόνο σε κάποιους ρόλους ή μόνο στον «ιδιοκτήτη»; | `403` |
| Αλλάζει κατάσταση, ή μπορεί να συγκρουστεί με ταυτόχρονη αλλαγή; | `409` |
| Δημιουργεί κάτι; | `201` αντί για `200` |

*Helpdesk:* το `POST /tickets/{number}/resolve` απαντά σε όλες «ναι» εκτός από την τελευταία, άρα έχει `200`, `400`, `401`, `403`, `404`, `409`. Ακριβώς αυτούς δηλώνει το OpenAPI (§4).

**Πώς ξέρετε ότι τελειώσατε:**
- [ ] Κάθε **βέλος** του state machine έχει endpoint, ή είναι γραμμένο κάτω από τον πίνακα ως «χωρίς endpoint» με τον λόγο.
- [ ] Κάθε **κουμπί και οθόνη** του Π5 που μιλά με τον server είναι μια γραμμή του πίνακα.
- [ ] Κάθε **endpoint** έχει κάποιον που το καλεί: κουμπί, οθόνη ή εξωτερικό σύστημα. Αν δεν έχει, δεν χρειάζεται.
- [ ] Κάθε γραμμή έχει **κωδικούς** απαιτήσεων (FR, BR).
- [ ] Το **ίδιο όνομα** παντού: user task (Π4), κουμπί (Π5), endpoint, `operationId`.
- [ ] **Κανένα** endpoint που αλλάζει κατάσταση με `PATCH {"status": …}` ή με `PUT`.

Αν μια γραμμή δεν συμπληρώνεται, συνήθως λείπει κάτι από το Π4 ή το Π5. Διορθώστε εκεί, όχι στο API. Το **γιατί** κάθε κανόνα εξηγείται στη διάλεξη της Ενότητας 7 (διαφάνειες «Το Δέντρο των Πόρων», «Κανόνες Ονοματολογίας», «Οι Μεταβάσεις: Τρεις Τρόποι», «Με Ποια Σειρά Ελέγχει ο Server»). Για να σχεδιάσετε τα endpoints σε εργαλείο με φόρμες, δείτε τον οδηγό Apidog του μαθήματος (στο eclass).

### 2.2 Ο πίνακας του Helpdesk

Η υπηρεσία είναι το module **Tickets** του API Application (Π3, ADR-001). Βάση: `https://helpdesk.example.gr/api/v1`. Κάθε user task του Π4 που αλλάζει κατάσταση, και κάθε κουμπί του Π5 που καλεί τον server, αντιστοιχεί σε **ένα** endpoint.

| User task (Π4) | Κουμπί / οθόνη (Π5) | Endpoint | `operationId` | Κωδικοί |
|---|---|---|---|---|
| Δημιουργία ticket | «Υποβολή ticket» · P2 | `POST /tickets` | `createTicket` | FR-10, FR-11, FR-12, FR-16 |
| — | «Τα tickets μου» · P1 | `GET /tickets` | `listTickets` | FR-13, FR-15, FR-03 |
| — | Ουρά ομάδας · C1 | `GET /tickets?status=OPEN&sort=-priority` | `listTickets` | FR-20 |
| — | Ticket · P4, C2, S2 | `GET /tickets/{number}` | `getTicket` | FR-13, NFR-09 |
| Ανάληψη → In Progress | «Ανάληψη» · C1, C2 | `POST /tickets/{number}/claim` | `claimTicket` | FR-21, BR-03, BR-04 |
| Ανάθεση σε agent → In Progress | «Ανάθεση…» · S2 | `POST /tickets/{number}/assign` | `assignTicket` | FR-26, FR-32 |
| — | «Αποδέσμευση» · C2, S2 | `POST /tickets/{number}/release` | `releaseTicket` | §5.2 |
| Αίτημα πληροφοριών → Pending | «Αίτημα πληροφοριών» · C2 | `POST /tickets/{number}/request-info` | `requestInfo` | FR-22, FR-31 |
| Επίλυση με σχόλιο → Resolved | «Επίλυση…» · C2 | `POST /tickets/{number}/resolve` | `resolveTicket` | FR-22, FR-31, §5.2 |
| Επιβεβαίωση επίλυσης | «Επιβεβαίωση» · P4 | `POST /tickets/{number}/confirm` | `confirmResolution` | §5.2 |
| — | «Δεν λύθηκε…» · P4 | `POST /tickets/{number}/reopen` | `reopenTicket` | §5.2 |
| Απάντηση πελάτη → In Progress | «Απάντηση» · P4 | `POST /tickets/{number}/comments` | `addComment` | FR-23, FR-32, §5.2 |
| Εργασία στο ticket | Σχόλιο / σημείωση · C2 | `POST /tickets/{number}/comments` | `addComment` | FR-23, FR-24 |
| — | Σχόλια · P4, C2 | `GET /tickets/{number}/comments` | `listComments` | FR-23, FR-24 |
| Απόφαση κλιμάκωσης (μέρος της) | «Αλλαγή προτεραιότητας…» · S2 | `PATCH /tickets/{number}` | `changePriority` | BR-05, FR-60 |
| — | Ιστορικό · C2, S2 | `GET /tickets/{number}/events` | `listTicketEvents` | FR-60, FR-61 |

«—»: η ενέργεια υπάρχει στο Π5 ή στην §5.2, αλλά όχι ως χωριστό user task του Π4.

**Μεταβάσεις χωρίς endpoint:** Pending → Closed (14 ημέρες) και Resolved → Closed (7 ημέρες χωρίς απάντηση). Τις κάνει περιοδική εργασία του server, με χρήστη «σύστημα» στο ιστορικό (§5.2). Οι Pending → In Progress και Pending → Open (BR-17) γίνονται μέσα στο `addComment`, και η In Progress → Open με την απενεργοποίηση ενός agent γίνεται από τη διαχείριση χρηστών (FR-04). Η μεταφορά σε άλλον agent ή ομάδα (FR-25), τα συνημμένα (FR-14), η σύνδεση με Closed ticket (FR-17) και το φίλτρο ημερομηνίας της FR-15 είναι **R2**: δεν είναι σε αυτή την έκδοση του API.

## 3. Κανόνες σχεδίασης του API

| Θέμα | Απόφαση | Γιατί |
|---|---|---|
| **Πόροι** | `/tickets`, `/tickets/{number}`, `/comments`, `/events` · ουσιαστικά στον πληθυντικό, kebab-case | REST επιπέδου 2 (Richardson) |
| **Δημόσιο id** | Ο αριθμός `HD-2026-00042` (FR-11), με `pattern: ^HD-\d{4}-\d{5}$` · το id της βάσης δεν εμφανίζεται | Σταθερό, αναγνώσιμο, δεν δένει τη σύμβαση με το σχήμα της βάσης |
| **Μεταβάσεις** | Μία ενέργεια `POST` ανά μετάβαση της §5.2 · το `PATCH` αλλάζει **μόνο** την προτεραιότητα | [ADR-015](../adr/0015-transitions-as-actions.md) |
| **Δημιουργία** | `201 Created` + `Location` · κεφαλίδα **`Idempotency-Key`** υποχρεωτική, στο ticket **και** στο σχόλιο | ADR-007, BR-08 |
| **Ταυτόχρονη ανάληψη** | Ατομικό `UPDATE … WHERE status='OPEN' AND assignee_id IS NULL` → `409 ALREADY_CLAIMED` | ADR-009, BR-03 |
| **Σφάλματα** | `application/problem+json` (RFC 9457), με σταθερό `code` και `errors[]` στο 400 | [ADR-016](../adr/0016-problem-details-errors.md) |
| **Λίστες** | Οι λίστες tickets πάντα με σελίδες: `page` (από 0), `size` (20, μέγιστο 100) · σχόλια και ιστορικό ενός ticket χωρίς σελίδες, γιατί είναι λίγα · φίλτρα `status`, `category`, `priority`, `assignee` · `sort` με `-` για φθίνουσα · σε ίση προτεραιότητα πρώτο το παλιότερο | NFR-02, FR-15, FR-20 |
| **Ασφάλεια** | `Bearer` JWT για χρήστες · `X-API-Key` ανά οργανισμό για εξωτερικά συστήματα (IF-02), μόνο σε δημιουργία (με `requesterEmail`, FR-16) και ανάγνωση (tickets και δημόσια σχόλια) · έως 60 αιτήματα/λεπτό ανά key, αλλιώς `429` · ρόλος και οργανισμός **από το token** | FR-01, FR-02, FR-16, IF-02, NFR-20 |
| **Απομόνωση οργανισμού** | Ticket άλλου οργανισμού → **404**, όχι 403 | NFR-09 |
| **Request schemas** | `additionalProperties: false` · `maxLength` σε κάθε string | OWASP API3, NFR-08 |
| **JSON** | camelCase · ημερομηνίες ISO 8601 σε UTC · enums σε κεφαλαία, ίδια με τον κώδικα · `null` για «δεν υπάρχει» | Συνέπεια· η ώρα Ελλάδας και οι ετικέτες στο UI (C-04) |
| **Έκδοση** | Στο path (`/api/v1`) · semver στο `info.version` · αλλαγή που σπάει → `v2` | IF-02: clients που δεν ελέγχουμε |

**Κωδικοί κατάστασης και σειρά ελέγχου.** Ο server ελέγχει με αυτή τη σειρά και σταματά στον πρώτο που αποτυγχάνει:

| Σειρά | Έλεγχος | Αν αποτύχει | `code` | Πού στον κώδικα |
|---|---|---|---|---|
| 1 | Έγκυρο token ή API key | 401 | `UNAUTHORIZED` | Spring Security |
| 2 | Έγκυρο σώμα και παράμετροι (σχήμα, όρια, υποχρεωτικά, μορφή αριθμού ticket) | 400 | `VALIDATION_FAILED` | web (`@Valid`)· `TicketNumber` (`InvalidTicketNumberException`) |
| 3 | Το ticket υπάρχει **και** το βλέπει ο χρήστης | 404 | `NOT_FOUND` | service + φίλτρο οργανισμού |
| 4 | Ο ρόλος/η ομάδα επιτρέπει την ενέργεια | 403 | `FORBIDDEN` | service (`AccessPolicy`) |
| 5 | Η κατάσταση επιτρέπει τη μετάβαση· το ticket δεν άλλαξε στο μεταξύ | 409 | `INVALID_TRANSITION`, `ALREADY_CLAIMED`, `TICKET_CLOSED`, `CONCURRENT_MODIFICATION` | domain (`TicketStatus.canMoveTo`) · `@Version` |
| — | Ίδιο `Idempotency-Key`, άλλο σώμα (μετά το 2) | 422 | `IDEMPOTENCY_MISMATCH` | φίλτρο idempotency |
| — | Πάνω από 60 αιτήματα/λεπτό με το ίδιο API key (μετά το 1) | 429 | `RATE_LIMITED` | φίλτρο rate limit |
| ✓ | Επιτυχία | 200 / 201 | — | — |

Το σχήμα του σώματος (2) ελέγχεται στον controller, **πριν** φορτωθεί το ticket. Αυτό δεν αλλάζει τίποτα για την ασφάλεια: ένα λάθος σώμα παίρνει 400 χωρίς να μάθει αν το ticket υπάρχει.

## 4. Το OpenAPI

Αρχείο: [`openapi.yaml`](openapi.yaml) (OpenAPI 3.0.3, έκδοση 1.1.5 της σύμβασης) · **14 operations** σε 11 paths · 16 schemas · 8 κοινές απαντήσεις στα `components/responses`.

| Ομάδα (tag) | Operations |
|---|---|
| **Tickets** | `createTicket`, `listTickets`, `getTicket`, `changePriority` |
| **Transitions** | `claimTicket`, `assignTicket`, `releaseTicket`, `requestInfo`, `resolveTicket`, `confirmResolution`, `reopenTicket` |
| **Comments** | `listComments`, `addComment` |
| **History** | `listTicketEvents` |

**Κοινά στοιχεία** (`components`):
- **parameters:** `TicketNumber` (path, με pattern), `IdempotencyKey` (header, uuid), `Page`, `Size`
- **schemas:** `CreateTicketRequest`, `ChangePriorityRequest`, `AssignRequest`, `CommentedActionRequest`, `CommentRequest` (requests, όλα με `additionalProperties: false`) · `Ticket`, `TicketSummary`, `TicketPage`, `Comment`, `TicketEvent`, `UserRef` (responses) · `TicketStatus`, `Category`, `Priority`, `Visibility` (enums) · `Problem` (RFC 9457 με `code` και `errors`)
- **responses:** `TicketUpdated` (200 των μεταβάσεων), `ValidationError` (400), `Unauthorized` (401), `Forbidden` (403), `NotFound` (404), `Conflict` (409, με παραδείγματα `invalidTransition`, `alreadyClaimed`, `ticketClosed` και `concurrentModification`), `IdempotencyMismatch` (422), `TooManyRequests` (429, με `Retry-After`)
- **securitySchemes:** `bearerAuth` (JWT), `apiKey` (`X-API-Key`)

**Παραδείγματα:** κάθε operation έχει παράδειγμα **request** (αν έχει σώμα) και **response** για την επιτυχία, με τα δεδομένα του σεναρίου της προδιαγραφής (`HD-2026-00042`, «Δεν φτάνουν τα email ειδοποιήσεων», Alfa ΑΕ). Τα σφάλματα έχουν παραδείγματα στις κοινές απαντήσεις.

**Ένα endpoint ολόκληρο**, η επίλυση:

```yaml
/tickets/{number}/resolve:
  parameters:
    - $ref: '#/components/parameters/TicketNumber'
  post:
    tags: [Transitions]
    operationId: resolveTicket
    summary: Επίλυση — IN_PROGRESS → RESOLVED (σχόλιο υποχρεωτικό)
    requestBody:
      required: true
      content:
        application/json:
          schema:
            $ref: '#/components/schemas/CommentedActionRequest'
          example:
            comment: Είχε λήξει το πιστοποιητικό του SMTP server· ανανεώθηκε.
    responses:
      '200': { $ref: '#/components/responses/TicketUpdated' }
      '400': { $ref: '#/components/responses/ValidationError' }
      '401': { $ref: '#/components/responses/Unauthorized' }
      '403': { $ref: '#/components/responses/Forbidden' }
      '404': { $ref: '#/components/responses/NotFound' }
      '409': { $ref: '#/components/responses/Conflict' }
```

### Πώς γράφεται το `openapi.yaml`

Δύο δρόμοι· η παράδοση είναι **πάντα** το `docs/d6-api/openapi.yaml` στο repo.

- **Απευθείας σε YAML, με preview:** VS Code με την επέκταση **OpenAPI (Swagger) Editor** (42Crunch): το κουμπί *Preview* δείχνει δίπλα **Swagger UI**, που ενημερώνεται καθώς γράφετε. Χωρίς εγκατάσταση: **Swagger Editor** (editor.swagger.io), με copy-paste από και προς το repo. (Η επέκταση προτείνει και «Security Audit» με λογαριασμό· για το Π6 αρκεί το preview.)
- **Με φόρμες, και το εργαλείο γράφει το YAML:** **Apidog** (apidog.com). Ορίζετε endpoints, παραμέτρους και schemas σε φόρμες, βλέπετε την τεκμηρίωση και ένα mock, και κάνετε **export σε OpenAPI 3** (Settings → Data Management → Export Data → OpenAPI). Βήμα-βήμα, με το `POST /tickets/{number}/resolve`: Οδηγός Apidog του μαθήματος (στο eclass). Το δωρεάν πλάνο καλύπτει μικρή ομάδα (ελέγξτε τα τρέχοντα όρια) και θέλει λογαριασμό. Εναλλακτικές: Stoplight (web), Apicurio Registry (Designer, ανοιχτού κώδικα, σε Docker).

**Μετά το export**, ελέγξτε ό,τι συνήθως λείπει ή περισσεύει:
- `operationId` σε κάθε operation, με τα ονόματα του πίνακα παραπάνω
- **παράδειγμα** request/response σε κάθε endpoint (§11.2)
- κοινές απαντήσεις και schemas στα `components`, με `$ref`, όχι αντίγραφα
- απαντήσεις σφάλματος (400, 409, 422) σε `application/problem+json`
- πεδία `x-apidog-…`: δεν σπάνε το validation, αλλά αφαιρούνται για να μένει καθαρή η σύμβαση

Στη συνέχεια το αρχείο περνά από το lint της ενότητας 5, όπως κάθε άλλο. Το εργαλείο σχεδίασης δηλώνεται στο README (ενότητα 11, αν χρησιμοποιήθηκε και AI). Στην παρουσίαση η ομάδα εξηγεί το **YAML**, όχι τις φόρμες.

**Preview σε Swagger UI πάνω στο mock** (μαζί με το Prism της ενότητας 9): με `servers: - url: http://localhost:4010` στο OpenAPI, το «Try it out» καλεί το mock.

```bash
docker run -p 8081:8080 -e SWAGGER_JSON=/api/openapi.yaml \
  -v "$PWD/docs/d6-api:/api" swaggerapi/swagger-ui          # → http://localhost:8081
```

## 5. Έλεγχος του OpenAPI

```bash
npx @redocly/cli lint docs/d6-api/openapi.yaml
```

Το αρχείο ελέγχεται σε **κάθε** PR που αλλάζει το `docs/d6-api/` (GitHub Actions):

```yaml
- name: Lint OpenAPI
  run: npx @redocly/cli lint docs/d6-api/openapi.yaml
```

**Τι ελέγχεται:** έγκυρο OpenAPI 3 · όλα τα `$ref` βρίσκουν τον στόχο τους · τα παραδείγματα ταιριάζουν με τα schemas · `operationId` σε κάθε operation, μοναδικό · περιγραφή σε κάθε απάντηση · ορισμένη ασφάλεια. Εναλλακτικά: επικόλληση στο **Swagger Editor** (editor.swagger.io).

**Αποτέλεσμα:** στο README γράφετε την εντολή και το αποτέλεσμα (π.χ. «Woohoo! Your API description is valid.», ή τις προειδοποιήσεις που μένουν και γιατί).

Εδώ: **έγκυρο, με μία προειδοποίηση** (`no-server-example.com`), γιατί το δεύτερο server είναι το `localhost:4010` του mock. Μένει σκόπιμα: το χρειάζεται το «Try it out» πάνω στο mock.

## 6. Class diagram σχεδίασης

Το module **Tickets**, σε τέσσερα πακέτα (επίπεδα), με τα ίδια ονόματα με τα components του Π3. Ο κανόνας εξάρτησης: web → service → domain ← persistence. Τα modules History και Identity & Access φαίνονται μόνο ως interfaces (`IHistory`, `IUserDirectory`).

![Class diagram σχεδίασης του module Tickets](uml/class-design.svg)

**Πού ζει κάθε κανόνας:**

| Απαίτηση | Κλάση / μέθοδος | Αποτυχία |
|---|---|---|
| Σχήμα δεδομένων (FR-10), σχόλιο επίλυσης (§5.2) | `CreateTicketRequest`, `CommentedActionRequest` (`@NotBlank`, `@Size`) | 400 |
| §5.2, BR-01, BR-02 | `TicketStatus.canMoveTo`, που καλείται από `Ticket.moveTo` | 409 |
| BR-03 | `Ticket.claim` / `release` · `TicketRepository.claimIfOpen` (ατομικό UPDATE) | 409 |
| FR-02, BR-04 | `AccessPolicy.canHandle` | 403 |
| §2, FR-23, FR-28 | `AccessPolicy.canComment` (οργανισμός), `canConfirm` (δημιουργός) | 403 |
| FR-03, NFR-09 | `AccessPolicy.canSee` και φίλτρο οργανισμού στο query | 404 |
| FR-11 | `TicketNumber` (value object με έλεγχο μορφής) · `TicketNumberGenerator` | — |
| FR-60 | `IHistory.record`, στην ίδια συναλλαγή | — |
| FR-30, FR-31 | `OutboxRepository.add`, στην ίδια συναλλαγή (ADR-002) | retry |

**Αποφάσεις που φαίνονται στο διάγραμμα:**
- **Rich domain:** το `Ticket` έχει μία μέθοδο ανά μετάβαση (`claim`, `resolve`, `reopen`…) και **κανέναν** public setter της κατάστασης. Ο πίνακας της §5.2 είναι δεδομένα μέσα στο enum `TicketStatus`.
- **DTO ≠ entity:** τα `CreateTicketRequest` και `TicketResponse` είναι records του πακέτου web· ο controller μετατρέπει το πρώτο σε `CreateTicketCommand`, record του service, ώστε το service να μην εξαρτάται από το web· το entity `Ticket` δεν φεύγει ποτέ ως JSON.
- **Αναφορά με id ανάμεσα σε modules:** το `Ticket` κρατά `assigneeId: Long [0..1]`, όχι `User` (ο χρήστης ανήκει στο Identity & Access).
- **Interfaces για ό,τι αλλάζει ή περνά όρια modules:** `ITicketService` (το προσφέρει το module, Π3 §3.5), `IHistory`, `IUserDirectory`, `AccessPolicy`, `TicketNumberGenerator`.

## 7. Sequence diagrams

### 7.1 Δημιουργία ticket με email (υποχρεωτικό)

Το συγχρονισμένο μέρος: μία συναλλαγή γράφει ticket, ιστορικό, outbox και κλειδί idempotency· η απάντηση **201** φεύγει χωρίς να περιμένει τον SMTP (FR-33).

![Δημιουργία ticket: το αίτημα](uml/seq-create.svg)

Το ασύγχρονο μέρος: Outbox Relay → RabbitMQ → Notification Worker → SMTP. Ο worker αγνοεί διπλά events (ADR-006)· αν ο SMTP δεν απαντά, retry για 24 ώρες και μετά Dead Letter Queue (NFR-06).

![Δημιουργία ticket: το email](uml/seq-create_001.svg)

### 7.2 Αλλαγή κατάστασης: επίλυση (υποχρεωτικό)

Κάθε έλεγχος ως `break` (σταματά εκεί με τον κωδικό του), με τη σειρά της ενότητας 3: 404 (δεν υπάρχει ή άλλος οργανισμός), 403 (όχι agent της ομάδας), 409 `INVALID_TRANSITION` (εκτός πίνακα §5.2), 409 `CONCURRENT_MODIFICATION` (`@Version`). Τη μετάβαση την ελέγχει το ίδιο το `Ticket`. Κατάσταση, ιστορικό με το σχόλιο (FR-60) και outbox γράφονται σε μία συναλλαγή.

![Αλλαγή κατάστασης: επίλυση](uml/seq-resolve.svg)

### 7.3 Ταυτόχρονη ανάληψη (προαιρετικό)

Δύο agents πατούν «Ανάληψη» μαζί (`par`). Το ατομικό UPDATE αλλάζει 1 γραμμή για τον πρώτο (200) και 0 για τον δεύτερο (409 `ALREADY_CLAIMED`). Κανένα lock στην εφαρμογή (BR-03, ADR-009).

![Ταυτόχρονη ανάληψη](uml/seq-claim.svg)

### 7.4 Ανωνυμοποίηση χρήστη (προστέθηκε με το Π8)

Το μητρώο διαγραφών γράφεται πριν από κάθε αλλαγή στη βάση, και το ιστορικό μόνο προσθέτει ([ADR-019](../adr/0019-anonymization-erasure-register.md), [Π8](../d8-change/README.md#7-ενημέρωση-των-μοντέλων)). Δεν είναι endpoint αυτού του API: ανήκει στο Identity & Access.

![Ανωνυμοποίηση χρήστη](uml/seq-anonymize.svg)

## 8. Συνέπεια ανάμεσα στα παραδοτέα

| Έλεγχος | Αποτέλεσμα |
|---|---|
| Κάθε user task του Π4 που αλλάζει κατάσταση έχει endpoint (ενότητα 2) | ✓ 7 από 7 · οι 2 αυτόματες μεταβάσεις χωρίς endpoint, με εξήγηση |
| Κάθε κουμπί του Π5 (ενέργειες ανά κατάσταση και ρόλο, Π5 §5) καλεί endpoint | ✓ · «Μεταφορά…» είναι R2 (FR-25) |
| Οι καταστάσεις έχουν τα **ίδια** ονόματα στην §5.2, στο Π4, στο enum `TicketStatus` και στο OpenAPI | ✓ `OPEN`, `IN_PROGRESS`, `PENDING`, `RESOLVED`, `CLOSED` |
| Κάθε `operationId` ⇄ μέθοδος του `ITicketService` ⇄ μήνυμα στα sequence | ✓ π.χ. `resolveTicket` ⇄ `resolve(number, comment, user)` |
| Κάθε `break` των sequence (404, 403, 409) υπάρχει στις απαντήσεις του endpoint στο OpenAPI | ✓ |
| Κάθε πεδίο των request schemas υπάρχει στο αντίστοιχο DTO του class diagram | ✓ |
| Τα πακέτα του class diagram αντιστοιχούν σε components του Π3 (C4 Επίπεδο 3) | ✓ · το SLA (R2) λείπει σκόπιμα |
| Τα ADR που αναφέρονται (002, 006, 007, 009, 015, 016) υπάρχουν στο [`docs/adr/`](../adr/README.md) | ✓ |

## 9. Mock server και δοκιμές (προαιρετικό)

```bash
npx @stoplight/prism-cli mock docs/d6-api/openapi.yaml      # → http://127.0.0.1:4010

curl -X POST http://127.0.0.1:4010/tickets \
  -H 'Authorization: Bearer test' \
  -H 'Idempotency-Key: 3f1c9a2e-7b4d-4e0a-9c1f-5d2b8e6a1c07' \
  -H 'Content-Type: application/json' \
  -d '{"title":"Δεν φτάνουν τα email","description":"Από χθες το πρωί κανένας δεν λαμβάνει email.","category":"TECHNICAL"}'
# → 201 με το παράδειγμα του OpenAPI

curl -X POST http://127.0.0.1:4010/tickets/HD-2026-00042/resolve \
  -H 'Authorization: Bearer test' -H 'Content-Type: application/json' \
  -H 'Prefer: code=409, example=invalidTransition' \
  -d '{"comment":"Ανανεώθηκε το πιστοποιητικό."}'
# → 409 INVALID_TRANSITION
```

Το Prism επιστρέφει τα παραδείγματα και ελέγχει τα αιτήματα με τα schemas. **Δεν** θυμάται κατάσταση και **δεν** ελέγχει τους κανόνες της §5.2. Το clickable mockup του Π5 μπορεί να καλεί το mock, ώστε να δείχνει «αληθινά» δεδομένα.

**Bruno:** import του `openapi.yaml` → συλλογή στο `docs/d6-api/bruno/`, με περιβάλλοντα `mock` (`localhost:4010`) και `local` (`localhost:8080`, το bonus). Τα αιτήματα που απορρίπτονται (400, 403, 404, 409) είναι ο σκελετός των test cases του Π7.

## 10. Υλοποίηση (bonus)

Η υλοποίηση είναι στο [`helpdesk-api/`](../../helpdesk-api/README.md), σε **Spring Boot** με PostgreSQL. *Στη δική σας παράδοση ο φάκελος λέγεται `src/`, με δικό του `src/README.md`.* Τρέχει με μία εντολή από τη ρίζα του repository:

```bash
docker compose up -d --build     # → http://localhost:8080/swagger-ui.html
```

Είναι **μέρος** της σύμβασης, όχι ολόκληρη. Το bonus ζητά ο κώδικας να ακολουθεί το OpenAPI, άρα οι διαφορές γράφονται:

| Σύμβαση (`openapi.yaml`) | Στον κώδικα |
|---|---|
| Base path `/api/v1` | `/api` |
| `createTicket`, `listTickets`, `getTicket`, `claimTicket`, `resolveTicket`, `confirmResolution`, `listComments`, `addComment` | υπάρχουν |
| `changePriority`, `assignTicket`, `releaseTicket`, `requestInfo`, `reopenTicket`, `listTicketEvents` | λείπουν (το `reopen` είναι άσκηση στο Παράρτημα Γ του βιβλίου) |
| `category` στη δημιουργία, `Idempotency-Key`, οργανισμοί, ομάδες, API key | λείπουν· ο πελάτης βλέπει μόνο τα δικά του tickets |
| Σύνδεση | προστέθηκε `POST /api/auth/token`, για τις δοκιμές |
| Email μέσω outbox και RabbitMQ (ADR-002) | απλή ειδοποίηση μέσα στην εφαρμογή |
| Σφάλματα `application/problem+json` με `code` (ADR-016) | υπάρχουν |

Μια ομάδα που παραδίδει το bonus γράφει τον ίδιο πίνακα στο `src/README.md`. Το springdoc-openapi δίνει το OpenAPI του κώδικα στο `/v3/api-docs`, και συγκρίνεται με το `openapi.yaml` (π.χ. με `oasdiff`). Ο κώδικας εξηγείται στο Παράρτημα Γ του βιβλίου και στο tutorial Spring Boot του μαθήματος.

## 11. Χρήση AI

| Τι | Εργαλείο | Πώς ελέγχθηκε |
|---|---|---|
| Πρώτο σχέδιο των schemas από την §7.1 και τον πίνακα της ενότητας 2 | Γενικός AI βοηθός | Redocly lint· αφαιρέθηκαν πεδία που δεν υπάρχουν στην προδιαγραφή (`dueDate`, κατάσταση `CANCELLED`) |
| Παραδείγματα request/response | Γενικός AI βοηθός | Ελέγχθηκαν με τα schemas (lint) και με το σενάριο της προδιαγραφής |
| Review: «ποια endpoints δεν δηλώνουν 404 ή 409;» | Γενικός AI βοηθός | Η ομάδα επιβεβαίωσε κάθε εύρημα στον πίνακα της ενότητας 3 |

Οι αποφάσεις σχεδίασης (ενότητα 3, ADR-015, ADR-016) και τα διαγράμματα είναι της ομάδας.

## 12. Pull Request και tag

- Όλα τα παραπάνω προστέθηκαν με **Pull Request** (`Refs #N` στο issue του Π6), με review και έγκριση από άλλο μέλος. Το lint του OpenAPI τρέχει στο CI και περνά.
- Ο reviewer ανοίγει το OpenAPI (Swagger Editor ή Redoc) και τα διαγράμματα, και ελέγχει:
  - [ ] Το `openapi.yaml` περνά validation (ενότητα 5)
  - [ ] **Κάθε** user task του Π4 που αλλάζει κατάσταση, και κάθε κουμπί του Π5, έχει γραμμή στον πίνακα της ενότητας 2
  - [ ] Κάθε endpoint έχει **παράδειγμα** request (αν έχει σώμα) και response, και **όλους** τους κωδικούς σφάλματος που μπορεί να επιστρέψει
  - [ ] Μη επιτρεπτή μετάβαση → **409**· ticket άλλου οργανισμού → **404** (NFR-09)
  - [ ] Τα σφάλματα είναι `application/problem+json` με `code`
  - [ ] Οι λίστες της κύριας οντότητας έχουν σελίδες· τα request schemas έχουν `additionalProperties: false`
  - [ ] Class diagram: τύποι, ορατότητα, πολλαπλότητες· κανένας public setter της κατάστασης· πακέτα = components του Π3
  - [ ] Sequence diagrams: μηνύματα = μέθοδοι του class diagram· `alt` για τα σφάλματα· όριο συναλλαγής· το email ασύγχρονα
  - [ ] Η λίστα συνέπειας της ενότητας 8 ισχύει
- Οι εικόνες των διαγραμμάτων ξαναβγαίνουν από το `.puml` στο **ίδιο** PR με κάθε αλλαγή.
- Το παραδοτέο κλείνει με git tag **`d6`**.
