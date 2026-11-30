package travelplanner.ui;

import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

/**
 * Layar 4: Simulasi perubahan harga/jadwal dan daftar alternatif.
 * (Implementasi lengkap pada modul UI berikutnya.)
 */
public class AlternativesScreen {

    public Scene buildScene(Stage stage) {
        Label placeholder = new Label("Layar: Perubahan & Alternatif – segera hadir");
        StackPane root = new StackPane(placeholder);
        return new Scene(root, 800, 600);
    }
}
