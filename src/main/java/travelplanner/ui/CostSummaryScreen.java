package travelplanner.ui;

import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

/**
 * Layar 3: Ringkasan biaya dan tombol konfirmasi.
 * (Implementasi lengkap pada modul UI berikutnya.)
 */
public class CostSummaryScreen {

    public Scene buildScene(Stage stage) {
        Label placeholder = new Label("Layar: Ringkasan Biaya – segera hadir");
        StackPane root = new StackPane(placeholder);
        return new Scene(root, 800, 600);
    }
}
