package travelplanner.ui;

import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

/**
 * Layar 2: Tampilan itinerari per hari beserta aktivitas.
 * (Implementasi lengkap pada modul UI berikutnya.)
 */
public class ItineraryScreen {

    public Scene buildScene(Stage stage) {
        Label placeholder = new Label("Layar: Itinerari – segera hadir");
        StackPane root = new StackPane(placeholder);
        return new Scene(root, 800, 600);
    }
}
