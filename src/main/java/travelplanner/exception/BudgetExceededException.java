package travelplanner.exception;

/**
 * Dilempar saat total biaya rencana melebihi anggaran (BR-05).
 */
public class BudgetExceededException extends Exception {
    public BudgetExceededException(String message) {
        super(message);
    }
}
