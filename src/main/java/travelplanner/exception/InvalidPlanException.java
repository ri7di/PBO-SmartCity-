package travelplanner.exception;

/**
 * Dilempar saat input rencana tidak valid (BR-09).
 * Contoh: jumlah malam ≤ 0 atau anggaran ≤ 0.
 */
public class InvalidPlanException extends Exception {
    public InvalidPlanException(String message) {
        super(message);
    }
}
