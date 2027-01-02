# Π3 — Αρχιτεκτονική του Helpdesk: ADRs και διαγράμματα (υπόδειγμα παράδοσης)

> **Υπόδειγμα.** Ο φάκελος δείχνει ένα ολοκληρωμένο Π3 για το Helpdesk, με τα κριτήρια αποδοχής του στον πρώτο πίνακα. Για το δικό σας σύστημα κρατάτε τη **δομή** και αλλάζετε το **περιεχόμενο**. Το Π3 έχει **δύο** φακέλους: τις αποφάσεις στο [`docs/adr/`](../adr/README.md) και τα διαγράμματα εδώ. Το **πώς** είναι στο Κεφάλαιο 11 του βιβλίου και στο Εργαστήριο της Ενότητας 4 (`lecture4-lab.pdf`, στο eclass).

## Αντιστοίχιση με τα κριτήρια αποδοχής

| Κριτήριο του Π3 | Ενότητα |
|---|---|
| Ένα αρχείο ανά απόφαση στο `docs/adr/` · κατάλογος στο `docs/adr/README.md` | [1](#1-δομή-φακέλων), [2.1](#21-κατάλογος-docsadrreadmemd) |
| Δομή Nygard· παραπομπές σε κωδικούς απαιτήσεων· αρνητικές συνέπειες | [ADR-001](../adr/0001-modular-monolith.md), [ADR-002](../adr/0002-async-email-queue.md), [ADR-013](../adr/0013-containers-managed-cloud-eu.md) |
| Τουλάχιστον τρία ADRs, έως μία σελίδα: δομή, επικοινωνία, μία ακόμη απόφαση | [2.2](#22-οι-τρεις-αποφάσεις) |
| Κάθε container δικαιολογείται από ADR ή απαίτηση | [3.2](#32-c4-containers) |
| C4 σε LikeC4 ή C4-PlantUML: Context, Containers, Components | [3.1](#31-c4-system-context)–[3.3](#33-c4-components-του-api) |
| UML Component: black-box με ονομασμένα interfaces (white-box προαιρετικό) | [3.4](#34-uml-component-black-box), [3.5](#35-uml-component-white-box-του-api-προαιρετικό) |
| UML Deployment της παραγωγής | [3.6](#36-uml-deployment-παραγωγή) |
| Κάθε ρόλος της §2 και κάθε διεπαφή της §7.2 στο Context ή στο Containers· κάθε component με FR | [3.1](#31-c4-system-context), [3.3](#33-c4-components-του-api) |
| Βέλη με ετικέτα και πρωτόκολλο· ό,τι δεν είναι στο R1 σημειωμένο | [3.2](#32-c4-containers) |
| Εικόνες στο `docs/architecture/img/`· `docs/architecture/README.md` | [1](#1-δομή-φακέλων), [3](#3-docsarchitecturereadmemd) |
| Pull Request με review και τη λίστα ελέγχου του Βήματος 7 · tag `d3` | [4](#4-pull-request-και-tag) |

---

## 1. Δομή φακέλων

```
docs/
├── adr/
│   ├── README.md                         ← κατάλογος (ενότητα 2.1)
│   ├── 0001-modular-monolith.md
│   ├── 0002-async-email-queue.md
│   └── 0013-containers-managed-cloud-eu.md   (εδώ υπάρχουν και τα υπόλοιπα)
└── architecture/
    ├── README.md                         ← μία παράγραφος ανά διάγραμμα (ενότητα 3)
    ├── helpdesk.c4                       ← C4 σε LikeC4 (ή .puml με C4-PlantUML)
    ├── helpdesk-components.puml          ← UML Component, black-box
    ├── helpdesk-api-whitebox.puml        ← UML Component, white-box (προαιρετικό)
    ├── helpdesk-deployment.puml          ← UML Deployment, παραγωγή
    └── img/                              ← εικόνες, ίδιες με τις τρέχουσες πηγές
```

Αρχεία: [`helpdesk.c4`](helpdesk.c4) · [`helpdesk-components.puml`](helpdesk-components.puml) · [`helpdesk-api-whitebox.puml`](helpdesk-api-whitebox.puml) · [`helpdesk-deployment.puml`](helpdesk-deployment.puml). Το C4 περνά το `npx likec4 validate docs/architecture` χωρίς λάθη· με `npx likec4 start docs/architecture` το βλέπετε στον browser. *Εναλλακτικά, το C4 γράφεται σε C4-PlantUML, με το ίδιο εργαλείο που χρησιμοποιείτε για τα UML.*

---

## 2. ADRs

### 2.1 Κατάλογος (`docs/adr/README.md`)

| # | Απόφαση | Κύριες απαιτήσεις |
|---|---|---|
| [ADR-001](../adr/0001-modular-monolith.md) | Modular monolith με χωριστό Notification Worker | NFR-01, NFR-03, FR-60/61, C-02 |
| [ADR-002](../adr/0002-async-email-queue.md) | Ασύγχρονη αποστολή email με ουρά (RabbitMQ και outbox) | NFR-01, NFR-06, FR-30–33, C-02 |
| [ADR-013](../adr/0013-containers-managed-cloud-eu.md) | Containers και managed cloud σε EU region | NFR-16, NFR-10, C-01 |

Κανόνες: ένα ADR = μία απόφαση· μετά την αποδοχή δεν διορθώνεται (γράφεται νέο ADR και το παλιό γίνεται *Superseded*)· κάθε επιχείρημα παραπέμπει σε κωδικό απαίτησης· οι αρνητικές συνέπειες είναι υποχρεωτικές.

*Το case study έχει συνολικά 19 ADRs, όλα στο [`docs/adr/`](../adr/README.md). Τα υπόλοιπα 16 αφορούν επόμενα θέματα (events, αξιοπιστία, API, κλιμάκωση, εγκατάσταση, προσωπικά δεδομένα) και **δεν** ζητούνται στο Π3. Γι' αυτό το τρίτο ADR εδώ είναι το `0013`: κρατά τον αριθμό του πλήρους καταλόγου. **Στη δική σας ομάδα** η αρίθμηση είναι συνεχής: `0001`, `0002`, `0003`.*

### 2.2 Οι τρεις αποφάσεις

| Το Π3 ζητά | ADR |
|---|---|
| **Δομή** του συστήματος | ADR-001 (modular monolith) |
| **Επικοινωνία** (σύγχρονη ή ασύγχρονη) | ADR-002 (email μέσω ουράς) |
| **Μία ακόμη** αρχιτεκτονική απόφαση, δικής σας επιλογής | ADR-013 (υποδομή). *Στο δικό σας σύστημα διαλέγετε την απόφαση· η §11 της προδιαγραφής σας (γραμμή Π3) προτείνει μερικές.* |

Κάθε ADR χωρά σε **μία σελίδα**.

---

## 3. `docs/architecture/README.md`

Μία παράγραφος ανά διάγραμμα, με links στα ADRs. Ό,τι δεν είναι στο R1 έχει tag `#later` στο C4 και διακεκομμένο περίγραμμα ή «R2» στην περιγραφή.

### 3.1 C4: System Context

Το Helpdesk ως ένα κουτί, οι ρόλοι που το χρησιμοποιούν και τα εξωτερικά συστήματα. Ο Agent και ο Supervisor είναι **ένας** actor: χρησιμοποιούν την ίδια κονσόλα· η διαφορά τους είναι θέμα δικαιωμάτων (FR-02), που φαίνεται στο Identity & Access (3.3).

![C4 Επίπεδο 1 — System Context του helpdesk](img/c4-context.png)

| Ρόλος της §2 / διεπαφή της §7.2 | Στο διάγραμμα | R1; |
|---|---|---|
| Πελάτης | actor «Πελάτης» | R1 |
| Agent υποστήριξης, Supervisor | actor «Agent / Supervisor» | R1 |
| Διευθυντής Υποστήριξης | actor «Διευθυντής» (`#later`) | R3 (dashboard) |
| Admin | actor «Admin» | R1 |
| IF-01 Email (SMTP) | «Εταιρικός SMTP server» | R1 |
| IF-02 REST API | «Συστήματα της εταιρείας» (`#later`) | R2 (FR-16, Should) |
| IF-03 Identity provider | «Identity Provider» (`#later`) | προαιρετικό (FR-05) |
| IF-04 Αποθήκευση αρχείων | «Object Storage», στο Containers (`#later`) | R2 (FR-14) |

### 3.2 C4: Containers

Τα containers του Helpdesk και πώς επικοινωνούν, με πρωτόκολλο σε κάθε βέλος (HTTPS, JSON/HTTPS, SQL, AMQP, SMTP, S3 API). Δεύτερη όψη «μόνο R1» δείχνει το σύστημα χωρίς τα στοιχεία `#later`.

![C4 Επίπεδο 2 — Containers του helpdesk](img/c4-containers.png)

![C4 Επίπεδο 2 — μόνο τα containers του R1](img/c4-containersR1.png)

| Container | Γιατί είναι χωριστό | Αιτιολόγηση |
|---|---|---|
| Web App | Εκτελείται στον browser του χρήστη | §2, FR-01 |
| API Application | Ένα deployable για όλη τη λογική | ADR-001 |
| Notification Worker | Διαφορετικό προφίλ αποτυχίας (SMTP) | ADR-001, ADR-002 |
| Message Broker | Τα email δεν καθυστερούν τον χρήστη | ADR-002, FR-33, NFR-06 |
| Βάση δεδομένων | Ticket, ιστορικό και outbox σε μία συναλλαγή· χωριστό σχήμα για τα `event_id` του worker | FR-60/61, ADR-002, ADR-006 |
| Object Storage (`#later`) | Τα συνημμένα εκτός βάσης | IF-04 (R2) |
| Μητρώο διαγραφών (`#later`) | Πρέπει να επιζεί από μια επαναφορά της βάσης | ADR-019, FR-62 (R2)· προστέθηκε με το Π8 |

### 3.3 C4: Components του API

Το εσωτερικό της κεντρικής υπηρεσίας, του API Application (ADR-001). Τα βέλη του API προς τη βάση και τον broker, στο Επίπεδο 2, φαίνονται εδώ ως βέλη των Repositories και του Outbox Relay.

![C4 Επίπεδο 3 — Components του API](img/c4-components.png)

| Component | Ευθύνη | Κωδικοί |
|---|---|---|
| REST Controllers | Endpoints `/tickets`, `/users`· έλεγχος εισόδου | FR-10, FR-13, FR-20–23, FR-04 |
| Identity & Access | Σύνδεση, ρόλοι, απομόνωση οργανισμού | FR-01, FR-02, FR-03, NFR-09 |
| Tickets | Δημιουργία, ανάληψη, κύκλος ζωής (§5) | FR-10–FR-23 |
| History | Αμετάβλητο ιστορικό αλλαγών | FR-60, FR-61 |
| SLA (`#later`) | Προθεσμίες και κλιμάκωση | FR-40–FR-42 (R2) |
| Repositories | Πρόσβαση στη βάση· ticket και event στην ίδια συναλλαγή | FR-60, FR-61, ADR-002 |
| Outbox Relay | Στέλνει τα events του outbox στον broker | FR-30–FR-33, ADR-002 |

### 3.4 UML Component: black-box

Τα containers του C4 Επιπέδου 2 που ανταλλάσσουν interfaces (χωρίς τη βάση και το Object Storage), με **ονομασμένα interfaces**: ποιος τα προσφέρει (συνεχής γραμμή, «μπαλάκι») και ποιος τα χρειάζεται (διακεκομμένο βέλος `<<use>>`).

![UML Component — black-box του helpdesk](img/helpdesk-components.png)

| Interface | Το προσφέρει | Το χρειάζεται |
|---|---|---|
| Tickets REST API | API Application | Web App |
| Event Bus | Message Broker | API Application, Notification Worker |
| SMTP | Εταιρικός SMTP (εξωτερικό, IF-01, C-02) | Notification Worker |

### 3.5 UML Component: white-box του API (προαιρετικό)

*Προαιρετικό στο Π3.* Το εσωτερικό του API Application, με τα **ίδια** components με το C4 Επίπεδο 3 (εκτός από το SLA, που είναι R2) και τα interfaces ανάμεσά τους (π.χ. `ITicketService`). Τα εξωτερικά interfaces (Tickets REST API, Event Bus, DataSource) περνούν από ports στο όριο του component.

![UML Component — white-box του API](img/helpdesk-api-whitebox.png)

### 3.6 UML Deployment: παραγωγή

Πού τρέχει κάθε artifact στην παραγωγή και πώς επικοινωνούν οι κόμβοι (ADR-013).

![UML Deployment — παραγωγή του helpdesk](img/helpdesk-deployment.png)

| Στοιχείο | Στο διάγραμμα | NFR / ADR |
|---|---|---|
| Πλήθος αντιγράφων | 2 app nodes · PostgreSQL primary + standby · RabbitMQ cluster ×3 | NFR-04 (διαθεσιμότητα), ADR-013 |
| Communication paths με πρωτόκολλο | HTTPS, SQL/TLS, AMQP/TLS, S3/HTTPS, SMTP/STARTTLS (VPN) | NFR-07 (το TLS τερματίζει στον Traefik, που ανοίγει νέα σύνδεση HTTPS ως τα app nodes) |
| Τοποθεσία δεδομένων | Όλα μέσα στο «EU region» | NFR-10, C-01, ADR-013 |
| Ό,τι δεν είναι στο R1 | Object storage με διακεκομμένο περίγραμμα, «R2, IF-04» | — |

**Από το component στο node («manifest»).** Στα nodes εγκαθίστανται **artifacts**, όχι components. Κάθε artifact «κουβαλά» (**«manifest»**) ένα component του UML Component / container του C4. Το διάγραμμα μένει καθαρό, και η αντιστοίχιση γράφεται εδώ:

| Artifact | «manifest» component / container | Nodes |
|---|---|---|
| `helpdesk-api:1.4.0` | API Application, με **όλα** τα εσωτερικά του components (Tickets, History, Repositories…) | app-node-1, app-node-2 |
| `helpdesk-worker:1.4.0` | Notification Worker | app-node-1, app-node-2 |
| SPA (στον browser) | Web App | PC / κινητό του χρήστη |
| — (managed υπηρεσία) | Βάση δεδομένων | PostgreSQL 17, primary + standby |
| — (managed υπηρεσία) | Message Broker | RabbitMQ cluster ×3 |

Στις managed υπηρεσίες δεν εγκαθιστούμε δικό μας artifact: ο node **είναι** η υπηρεσία. Ο Traefik δεν αντιστοιχεί σε component: είναι υποδομή (ADR-011), γι' αυτό εμφανίζεται μόνο εδώ. Αν προτιμάτε, το «manifest» μπαίνει και μέσα στο διάγραμμα (`artifact "helpdesk-api:1.4.0" as a` · `component "API Application" as c` · `a ..> c : <<manifest>>`), αλλά με πολλά artifacts το διάγραμμα γεμίζει.

*Το διάγραμμα του helpdesk δείχνει επιπλέον στερεότυπα σε κάθε node και εκδόσεις στα artifacts (`helpdesk-api:1.4.0`)· είναι **προαιρετικά**.*

---

## 4. Pull Request και tag

- Όλα τα παραπάνω προστέθηκαν με **Pull Request** (`Refs #N` στο issue του Π3), με review και έγκριση από άλλο μέλος.
- Ο reviewer ελέγχει κάθε όψη με τη **λίστα ελέγχου του Βήματος 7** του εργαστηρίου: τίτλος, όνομα/είδος/περιγραφή/τεχνολογία σε κάθε στοιχείο, ετικέτα και πρωτόκολλο σε κάθε βέλος, κανένα `[...]`, ρόλοι και διεπαφές, containers με αιτιολόγηση, components με FR, σήμανση R2, ονομασμένα interfaces στο UML Component και πρωτόκολλα στο Deployment.
- Οι εικόνες στο `docs/architecture/img/` ξαναβγαίνουν από τις πηγές πριν το merge.
- Το παραδοτέο κλείνει με git tag **`d3`**.
