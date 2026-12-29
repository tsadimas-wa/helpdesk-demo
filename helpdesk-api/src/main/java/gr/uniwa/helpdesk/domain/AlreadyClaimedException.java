package gr.uniwa.helpdesk.domain;

/** Το ticket το έχει ήδη αναλάβει κάποιος agent. */
public class AlreadyClaimedException extends RuntimeException {
    public AlreadyClaimedException(String number) {
        super("Το " + number + " έχει ήδη ανατεθεί");
    }
}
