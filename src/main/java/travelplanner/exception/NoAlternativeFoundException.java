package travelplanner.exception;

/**
 * Dilempar saat tidak ada rencana alternatif dalam anggaran (BR-08).
 */
public class NoAlternativeFoundException extends Exception {
    public NoAlternativeFoundException(String message) {
        super(message);
    }
}
