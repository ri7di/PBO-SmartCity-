package travelplanner.ui;

import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

/**
 * Layar 1: Form pembuatan rencana baru.
 * (Implementasi lengkap pada modul UI berikutnya.)
 */
public class CreatePlanScreen {

    public Scene buildScene(Stage stage) {
        Label placeholder = new Label("Layar: Buat Rencana – segera hadir");
        StackPane root = new StackPane(placeholder);
        return new Scene(root, 800, 600);
    }
}
