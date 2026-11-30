package travelplanner;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.geometry.Pos;
import javafx.stage.Stage;

/**
 * Entry point aplikasi Smart Travel Planner.
 * Extends Application untuk JavaFX (konsep Inheritance dari framework).
 *
 * Jalankan dengan: mvn javafx:run
 */
public class Main extends Application {

    @Override
    public void start(Stage primaryStage) {
        // Jendela kosong awal – layar penuh akan diganti pada modul UI
        Label title = new Label("Smart Travel Planner");
        title.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");

        Label subtitle = new Label("UAS PBO 2026 – Tema D20");
        subtitle.setStyle("-fx-font-size: 14px; -fx-text-fill: #666666;");

        VBox root = new VBox(12, title, subtitle);
        root.setAlignment(Pos.CENTER);

        Scene scene = new Scene(root, 900, 650);

        primaryStage.setTitle("Smart Travel Planner & Budget Management");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
