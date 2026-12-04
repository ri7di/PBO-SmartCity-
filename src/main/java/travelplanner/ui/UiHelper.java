package travelplanner.ui;

import javafx.scene.control.Alert;
import javafx.scene.control.Label;

import java.text.NumberFormat;
import java.util.Locale;

/**
 * Utilitas antarmuka JavaFX bersama (Alert error/info/warning dan format Rupiah).
 * Menghindari duplikasi pembuatan dialog Alert di tiap layar.
 */
public final class UiHelper {

    private static final Locale ID_LOCALE = Locale.forLanguageTag("id-ID");

    private UiHelper() {}

    /** Menampilkan dialog error berbasis Alert (Exception Handling di UI) */
    public static void showError(String title, String message) {
        showAlert(Alert.AlertType.ERROR, title, message);
    }

    /** Menampilkan dialog peringatan berbasis Alert */
    public static void showWarning(String title, String message) {
        showAlert(Alert.AlertType.WARNING, title, message);
    }

    /** Menampilkan dialog informasi berbasis Alert */
    public static void showInfo(String title, String message) {
        showAlert(Alert.AlertType.INFORMATION, title, message);
    }

    private static void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    /** Format angka ke mata uang Rupiah, mis. Rp 1.500.000 */
    public static String formatRupiah(double amount) {
        NumberFormat nf = NumberFormat.getNumberInstance(ID_LOCALE);
        nf.setMaximumFractionDigits(0);
        return "Rp " + nf.format(Math.round(amount));
    }

    /** Membuat label judul bagian dengan style konsisten */
    public static Label sectionTitle(String text) {
        Label label = new Label(text);
        label.setStyle("-fx-font-size: 15px; -fx-font-weight: bold;");
        return label;
    }
}
