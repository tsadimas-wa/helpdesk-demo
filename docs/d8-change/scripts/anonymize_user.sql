-- docs/d8-change/scripts/anonymize_user.sql   (CR-01, FR-62, ADR-019)
-- Εκτέλεση μόνο από το pipeline: psql -v user_id=… -v dpo_ref=…
-- Η εγγραφή στο μητρώο γίνεται από το job ΠΡΙΝ από αυτό το script.
-- Idempotent: δεύτερη εκτέλεση δεν αλλάζει τίποτα.
BEGIN;

UPDATE app_user
   SET name          = 'Διαγραμμένος χρήστης',
       email         = 'deleted-' || id || '@invalid',     -- RFC 2606
       password_hash = '!',                                -- κανένας κωδικός δεν ταιριάζει
       active        = false
 WHERE id = :user_id
   AND email NOT LIKE 'deleted-%@invalid';

INSERT INTO ticket_event (ticket_id, type, user_id, new_value, occurred_at)
SELECT t.id, 'ANONYMIZED', NULL, :'dpo_ref', now()
  FROM ticket t
 WHERE t.customer_id = :user_id
   AND NOT EXISTS (SELECT 1 FROM ticket_event e
                    WHERE e.ticket_id = t.id AND e.type = 'ANONYMIZED');

DELETE FROM outbox                                          -- ADR-004: email στο payload
 WHERE sent_at IS NOT NULL
   AND payload ->> 'recipientUserId' = :'user_id';

COMMIT;
