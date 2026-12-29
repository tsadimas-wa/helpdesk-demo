// Helpdesk σε SysML v2 — το μοντέλο του Παραρτήματος Δ.
// Ένα μέρος του συστήματος: η παραγωγή (Κεφάλαιο 11), ο κύκλος ζωής του ticket (Κεφάλαιο 9)
// και η απαίτηση NFR-04, από το κείμενο ως τον έλεγχο.
// Ελέγχθηκε με τον SysML kernel 0.62.0. Οι τιμές διαθεσιμότητας είναι υποθέσεις.

package Helpdesk {
    private import ScalarValues::*;

    // ---------- Δομή: ορισμοί ----------

    item def Request;
    item def Response;
    item def Query;
    item def Rows;
    item def Email;

    port def HttpPort {
        in item request : Request;
        out item response : Response;
    }
    port def SqlPort {
        in item query : Query;
        out item rows : Rows;
    }
    port def SmtpPort {
        in item email : Email;
    }

    part def Node {
        doc /* Κόμβος της παραγωγής. */
        attribute availability : Real;      // 0.0 έως 1.0
    }
    part def LoadBalancer :> Node {
        port front : HttpPort;
        port back : ~HttpPort;
    }
    part def AppNode :> Node {
        port http : HttpPort;
        port sql : ~SqlPort;
        port smtp : ~SmtpPort;
    }
    part def Database :> Node {
        port sql : SqlPort;
    }
    part def SmtpServer {
        port smtp : SmtpPort;
    }

    // ---------- Υπολογισμός ----------

    calc def Redundant {
        doc /* Δύο κόμβοι παράλληλα: πέφτουν μόνο αν πέσουν και οι δύο. */
        in a : Real;
        in b : Real;
        return : Real = 1.0 - (1.0 - a) * (1.0 - b);
    }

    // ---------- Δομή: σύνθεση ----------

    part def Production {
        part balancer : LoadBalancer;
        part app1 : AppNode;
        part app2 : AppNode;
        part db : Database;
        ref part mail : SmtpServer;         // δεν ανήκει στο Helpdesk (C-02)

        interface connect balancer.back to app1.http;
        interface connect balancer.back to app2.http;
        interface connect app1.sql to db.sql;
        interface connect app2.sql to db.sql;
        interface connect app1.smtp to mail.smtp;
        interface connect app2.smtp to mail.smtp;

        // η σύγχρονη διαδρομή: load balancer, ένα από τα δύο app nodes, βάση
        attribute uptime : Real = balancer.availability
            * Redundant(app1.availability, app2.availability)
            * db.availability;

        constraint enoughUptime { AtLeast(uptime, 0.995) }
    }

    // ---------- Απαιτήσεις ----------

    constraint def AtLeast {
        in value : Real;
        in limit : Real;
        value >= limit
    }

    requirement def <'NFR-04'> Availability {
        doc /* Διαθεσιμότητα τουλάχιστον 99,5% σε εργάσιμες ώρες,
             * μετρημένη μηνιαία. */
        subject production : Production;
        require constraint { AtLeast(production.uptime, 0.995) }
    }
    requirement def <'NFR-06'> NoLostEmail {
        doc /* Κανένα email δεν χάνεται αν ο SMTP server είναι
             * προσωρινά μη διαθέσιμος. */
        subject production : Production;
    }

    requirement availability : Availability;
    requirement noLostEmail : NoLostEmail;

    // ---------- Δύο σχέδια ----------

    part planned : Production {
        part :>> balancer { attribute :>> availability = 0.999; }
        part :>> app1 { attribute :>> availability = 0.995; }
        part :>> app2 { attribute :>> availability = 0.995; }
        part :>> db { attribute :>> availability = 0.9995; }
    }
    part singleNode : Production {
        part :>> balancer { attribute :>> availability = 0.999; }
        part :>> app1 { attribute :>> availability = 0.995; }
        part :>> app2 { attribute :>> availability = 0.0; }    // σαν να λείπει
        part :>> db { attribute :>> availability = 0.9995; }
    }

    satisfy availability by planned;

    // ---------- Επαλήθευση ----------

    verification def MeasureUptime {
        doc /* Μηνιαία μέτρηση από το monitoring, σε εργάσιμες ώρες. */
        subject production : Production;
        objective { verify availability; }
    }

    // ---------- Συμπεριφορά: ο κύκλος ζωής του ticket (§5.2) ----------

    item def Claim;
    item def RequestInfo;
    item def CustomerReply;
    item def Resolve;
    item def Release;
    item def Reopen;
    item def Confirm;
    item def DeadlineExpired;

    item def Ticket {
        attribute hasAgent : Boolean;
        exhibit state lifecycle : TicketStates {
            attribute :>> assigned = hasAgent;
        }
    }

    state def TicketStates {
        attribute assigned : Boolean;

        entry; then open;

        state open;
        state inProgress;
        state pending;
        state resolved;
        state closed;

        transition first open accept Claim then inProgress;
        transition first inProgress accept RequestInfo then pending;
        transition first inProgress accept Resolve then resolved;
        transition first inProgress accept Release then open;
        transition first pending accept CustomerReply if assigned then inProgress;
        transition first pending accept CustomerReply if not assigned then open;
        transition first pending accept DeadlineExpired then closed;
        transition first resolved accept Reopen if assigned then inProgress;
        transition first resolved accept Reopen if not assigned then open;
        transition first resolved accept Confirm then closed;
        transition first resolved accept DeadlineExpired then closed;
    }
}
