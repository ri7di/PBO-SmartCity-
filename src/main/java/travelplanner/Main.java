package travelplanner;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.stage.Stage;
import travelplanner.model.TripPlan;
import travelplanner.repository.PlanRepository;
import travelplanner.service.TravelPlanner;
import travelplanner.ui.*;

/**
 * Entry point aplikasi Smart Travel Planner & Budget Management.
 * Menerapkan konsep PBO:
 *  - Inheritance        : extends javafx.application.Application
 *  - Exception Handling : menangkap kegagalan muat data/aksi UI dan menampilkannya lewat Alert.
 *
 * Jalankan dengan: mvn javafx:run
 */
public class Main extends Application {

    private Label activeBannerLabel;

    @Override
    public void start(Stage primaryStage) {
        try {
            PlanRepository repository = new PlanRepository();
            PlanRepository.CatalogData catalogData = repository.loadCatalog();
            TravelPlanner planner = new TravelPlanner();
            PlannerContext context = new PlannerContext(planner, repository, catalogData);

            // Header banner untuk menunjukkan rencana aktif dan status saat berpindah tab
            Label appTitle = new Label("Smart Travel Planner");
            appTitle.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: white;");

            activeBannerLabel = new Label();
            activeBannerLabel.setStyle("-fx-font-size: 13px; -fx-text-fill: #e2e8f0;");

            Region spacer = new Region();
            HBox.setHgrow(spacer, Priority.ALWAYS);

            HBox header = new HBox(12, appTitle, spacer, activeBannerLabel);
            header.setPadding(new Insets(12, 16, 12, 16));
            header.setStyle("-fx-background-color: #1e293b;");

            context.addRefreshListener(() -> updateBanner(context.getActivePlan()));
            updateBanner(context.getActivePlan());

            // TabPane berisi 4 tab utama sesuai spesifikasi (tanpa FXML)
            TabPane tabPane = new TabPane();
            tabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);

            CreatePlanScreen createPlanScreen = new CreatePlanScreen(context);
            ItineraryScreen itineraryScreen = new ItineraryScreen(context);
            CostSummaryScreen costSummaryScreen = new CostSummaryScreen(context);
            AlternativesScreen alternativesScreen = new AlternativesScreen(context);

            tabPane.getTabs().addAll(
                    new Tab("Buat Rencana", createPlanScreen.buildView()),
                    new Tab("Itinerari", itineraryScreen.buildView()),
                    new Tab("Ringkasan Biaya", costSummaryScreen.buildView()),
                    new Tab("Perubahan dan Alternatif", alternativesScreen.buildView())
            );

            BorderPane root = new BorderPane();
            root.setTop(header);
            root.setCenter(tabPane);

            Scene scene = new Scene(root, 980, 680);
            primaryStage.setTitle("Smart Travel Planner & Budget Management (D20)");
            primaryStage.setScene(scene);
            primaryStage.show();
        } catch (Exception ex) {
            UiHelper.showError("Gagal Memulai Aplikasi",
                    "Terjadi kesalahan saat memuat aplikasi:\n" + ex.getMessage());
        }
    }

    private void updateBanner(TripPlan plan) {
        if (activeBannerLabel == null) return;
        if (plan == null) {
            activeBannerLabel.setText("Belum ada rencana aktif");
        } else {
            String dest = (plan.getDestination() != null) ? plan.getDestination().getCity() : "-";
            activeBannerLabel.setText("Aktif: " + plan.getId()
                    + " (" + dest + ") | Status: " + plan.getStatus());
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
