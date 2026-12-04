package travelplanner.ui;

import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.util.StringConverter;
import travelplanner.model.Activity;
import travelplanner.model.ItineraryDay;
import travelplanner.model.TripPlan;

import java.util.List;

/**
 * Tab 2: Penyusunan itinerari harian (maks. 3 aktivitas per hari, BR-06).
 * Menggunakan ComboBox hari, ListView saran aktivitas dan aktivitas hari ini,
 * serta Alert jika input belum lengkap atau kapasitas harian penuh.
 */
public class ItineraryScreen {

    private final PlannerContext context;

    private Label planInfoLabel;
    private ComboBox<ItineraryDay> dayCombo;
    private CheckBox showAllCheck;
    private ListView<Activity> availableListView;
    private ListView<Activity> scheduledListView;

    public ItineraryScreen(PlannerContext context) {
        this.context = context;
        context.addRefreshListener(this::refreshView);
    }

    /** Membangun layout Tab "Itinerari" secara manual (tanpa FXML) */
    public Node buildView() {
        planInfoLabel = new Label();
        planInfoLabel.setStyle("-fx-font-weight: bold;");

        dayCombo = new ComboBox<>();
        dayCombo.setPrefWidth(200);
        dayCombo.setConverter(new StringConverter<>() {
            @Override public String toString(ItineraryDay d) {
                return (d == null) ? "" : "Hari ke-" + d.getDayNumber()
                        + " (" + d.getActivities().size() + "/" + ItineraryDay.MAX_ACTIVITIES + ")";
            }
            @Override public ItineraryDay fromString(String s) { return null; }
        });
        dayCombo.setOnAction(e -> refreshScheduledList());

        showAllCheck = new CheckBox("Tampilkan semua aktivitas destinasi");
        showAllCheck.setOnAction(e -> refreshAvailableList());

        HBox topControls = new HBox(14, new Label("Pilih Hari:"), dayCombo, showAllCheck);
        topControls.setPadding(new Insets(4, 0, 8, 0));

        // Kiri: saran aktivitas sesuai preferensi
        availableListView = new ListView<>();
        availableListView.setCellFactory(lv -> createActivityCell());

        Button addBtn = new Button("Tambah ke Hari Ini →");
        addBtn.setStyle("-fx-background-color: #16a34a; -fx-text-fill: white; -fx-font-weight: bold;");
        addBtn.setOnAction(e -> handleAddActivity());

        VBox leftCol = new VBox(8,
                UiHelper.sectionTitle("Saran Aktivitas (Sesuai Preferensi)"),
                availableListView,
                addBtn);
        VBox.setVgrow(availableListView, Priority.ALWAYS);
        HBox.setHgrow(leftCol, Priority.ALWAYS);

        // Kanan: aktivitas terjadwal pada hari terpilih
        scheduledListView = new ListView<>();
        scheduledListView.setCellFactory(lv -> createActivityCell());

        Button removeBtn = new Button("Hapus dari Hari Ini");
        removeBtn.setStyle("-fx-background-color: #dc2626; -fx-text-fill: white;");
        removeBtn.setOnAction(e -> handleRemoveActivity());

        VBox rightCol = new VBox(8,
                UiHelper.sectionTitle("Aktivitas Terjadwal (Maks. 3/hari)"),
                scheduledListView,
                removeBtn);
        VBox.setVgrow(scheduledListView, Priority.ALWAYS);
        HBox.setHgrow(rightCol, Priority.ALWAYS);

        HBox listsBox = new HBox(16, leftCol, rightCol);
        VBox.setVgrow(listsBox, Priority.ALWAYS);

        VBox root = new VBox(10, planInfoLabel, topControls, listsBox);
        root.setPadding(new Insets(16));

        refreshView();
        return root;
    }

    private ListCell<Activity> createActivityCell() {
        return new ListCell<>() {
            @Override
            protected void updateItem(Activity item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item.getName() + " [" + item.getCategory() + "] - "
                            + UiHelper.formatRupiah(item.getPrice()) + "/org ("
                            + item.getDurationHours() + " jam)");
                }
            }
        };
    }

    private void handleAddActivity() {
        try {
            TripPlan plan = context.getActivePlan();
            if (plan == null) {
                UiHelper.showWarning("Belum Ada Rencana", "Buat atau pilih rencana perjalanan terlebih dahulu.");
                return;
            }
            ItineraryDay day = dayCombo.getValue();
            if (day == null) {
                UiHelper.showWarning("Pilih Hari", "Pilih hari itinerari terlebih dahulu.");
                return;
            }
            Activity selected = availableListView.getSelectionModel().getSelectedItem();
            if (selected == null) {
                UiHelper.showWarning("Pilih Aktivitas", "Pilih aktivitas yang ingin ditambahkan.");
                return;
            }
            if (day.getActivities().size() >= ItineraryDay.MAX_ACTIVITIES) {
                UiHelper.showError("Batas Aktivitas Tercapai",
                        "Setiap hari maksimal berisi " + ItineraryDay.MAX_ACTIVITIES + " aktivitas (BR-06).");
                return;
            }
            if (day.getActivities().contains(selected)) {
                UiHelper.showWarning("Sudah Terdaftar", "Aktivitas ini sudah ada pada Hari ke-" + day.getDayNumber() + ".");
                return;
            }

            day.addActivity(selected);
            context.saveAllPlans();
            context.notifyRefresh();
        } catch (Exception ex) {
            UiHelper.showError("Gagal Menambah Aktivitas", ex.getMessage());
        }
    }

    private void handleRemoveActivity() {
        try {
            TripPlan plan = context.getActivePlan();
            ItineraryDay day = dayCombo.getValue();
            Activity selected = scheduledListView.getSelectionModel().getSelectedItem();
            if (plan == null || day == null || selected == null) {
                UiHelper.showWarning("Pilih Aktivitas", "Pilih aktivitas terjadwal yang akan dihapus.");
                return;
            }

            day.removeActivity(selected);
            context.saveAllPlans();
            context.notifyRefresh();
        } catch (Exception ex) {
            UiHelper.showError("Gagal Menghapus Aktivitas", ex.getMessage());
        }
    }

    private void refreshView() {
        if (planInfoLabel == null) return;
        TripPlan plan = context.getActivePlan();
        if (plan == null) {
            planInfoLabel.setText("Belum ada rencana aktif.");
            dayCombo.setItems(FXCollections.observableArrayList());
            availableListView.setItems(FXCollections.observableArrayList());
            scheduledListView.setItems(FXCollections.observableArrayList());
            return;
        }

        // Pastikan daftar hari tersedia minimal sebanyak nights
        if (plan.getDays().isEmpty()) {
            for (int i = 1; i <= Math.max(1, plan.getNights()); i++) {
                plan.addDay(new ItineraryDay(i));
            }
        }

        planInfoLabel.setText("Rencana Aktif: " + plan.getId()
                + " | Destinasi: " + plan.getDestination().getName()
                + " | Durasi: " + plan.getNights() + " malam");

        ItineraryDay prevDay = dayCombo.getValue();
        dayCombo.setItems(FXCollections.observableArrayList(plan.getDays()));
        if (prevDay != null && plan.getDays().contains(prevDay)) {
            dayCombo.setValue(prevDay);
        } else if (!plan.getDays().isEmpty()) {
            dayCombo.getSelectionModel().selectFirst();
        }

        refreshAvailableList();
        refreshScheduledList();
    }

    private void refreshAvailableList() {
        TripPlan plan = context.getActivePlan();
        if (plan == null || plan.getDestination() == null) {
            availableListView.setItems(FXCollections.observableArrayList());
            return;
        }
        try {
            List<Activity> items = showAllCheck.isSelected()
                    ? plan.getDestination().getActivities()
                    : context.getPlanner().suggestActivities(plan);
            availableListView.setItems(FXCollections.observableArrayList(items));
        } catch (Exception ex) {
            UiHelper.showError("Gagal Memuat Aktivitas", ex.getMessage());
        }
    }

    private void refreshScheduledList() {
        ItineraryDay day = dayCombo.getValue();
        if (day == null) {
            scheduledListView.setItems(FXCollections.observableArrayList());
            return;
        }
        scheduledListView.setItems(FXCollections.observableArrayList(day.getActivities()));
    }
}
