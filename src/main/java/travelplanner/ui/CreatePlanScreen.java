package travelplanner.ui;

import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.util.StringConverter;
import travelplanner.exception.InvalidPlanException;
import travelplanner.model.*;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Tab 1: Form pembuatan rencana perjalanan baru dan pemilihan rencana tersimpan.
 * Menggunakan ComboBox, ListView, CheckBox, dan Alert untuk menangani InvalidPlanException.
 */
public class CreatePlanScreen {

    private final PlannerContext context;

    private TextField travelerField;
    private ComboBox<Destination> destinationCombo;
    private ComboBox<Transportation> transportCombo;
    private ComboBox<Accommodation> accomCombo;
    private TextField peopleField;
    private TextField nightsField;
    private TextField budgetField;
    private CheckBox roundTripCheck;
    private List<CheckBox> prefChecks;
    private ListView<TripPlan> plansListView;

    public CreatePlanScreen(PlannerContext context) {
        this.context = context;
        context.addRefreshListener(this::refreshPlansList);
    }

    /** Membangun layout Tab "Buat Rencana" secara manual (tanpa FXML) */
    public Node buildView() {
        GridPane form = new GridPane();
        form.setHgap(12);
        form.setVgap(10);
        form.setPadding(new Insets(12));

        Traveler defaultTraveler = context.getDefaultTraveler();
        travelerField = new TextField(defaultTraveler.getName());
        travelerField.setPromptText("Nama traveler");

        destinationCombo = new ComboBox<>(
                FXCollections.observableArrayList(context.getCatalogData().getDestinations()));
        destinationCombo.setPrefWidth(320);
        destinationCombo.setConverter(new StringConverter<>() {
            @Override public String toString(Destination d) {
                return (d == null) ? "" : d.getName() + " (" + d.getCity() + ")";
            }
            @Override public Destination fromString(String s) { return null; }
        });

        transportCombo = new ComboBox<>();
        transportCombo.setPrefWidth(320);
        transportCombo.setConverter(new StringConverter<>() {
            @Override public String toString(Transportation t) {
                return (t == null) ? "" : t.getDescription() + " - " + UiHelper.formatRupiah(t.getBasePrice()) + "/org";
            }
            @Override public Transportation fromString(String s) { return null; }
        });

        accomCombo = new ComboBox<>();
        accomCombo.setPrefWidth(320);
        accomCombo.setConverter(new StringConverter<>() {
            @Override public String toString(Accommodation a) {
                return (a == null) ? "" : a.getDescription() + " - " + UiHelper.formatRupiah(a.getPricePerNight()) + "/mlm";
            }
            @Override public Accommodation fromString(String s) { return null; }
        });

        // Filter opsi transportasi & akomodasi saat destinasi berubah
        destinationCombo.setOnAction(e -> updateTransportAndAccomOptions());
        if (!destinationCombo.getItems().isEmpty()) {
            destinationCombo.getSelectionModel().selectFirst();
            updateTransportAndAccomOptions();
        }

        peopleField = new TextField("2");
        nightsField = new TextField("2");
        budgetField = new TextField("8000000");
        roundTripCheck = new CheckBox("Pulang-pergi (biaya transportasi × 2)");
        roundTripCheck.setSelected(true);

        // Preferensi kategori aktivitas
        String[] categories = {"ALAM", "BUDAYA", "KULINER", "BELANJA", "PETUALANGAN"};
        prefChecks = new java.util.ArrayList<>();
        FlowPane prefPane = new FlowPane(10, 6);
        for (String cat : categories) {
            CheckBox cb = new CheckBox(cat);
            if (defaultTraveler.getPreferences().contains(cat)) {
                cb.setSelected(true);
            }
            prefChecks.add(cb);
            prefPane.getChildren().add(cb);
        }

        int row = 0;
        form.add(new Label("Nama Traveler:"), 0, row);
        form.add(travelerField, 1, row++);

        form.add(new Label("Destinasi:"), 0, row);
        form.add(destinationCombo, 1, row++);

        form.add(new Label("Transportasi:"), 0, row);
        form.add(transportCombo, 1, row++);

        form.add(new Label("Akomodasi:"), 0, row);
        form.add(accomCombo, 1, row++);

        form.add(new Label("Jumlah Orang:"), 0, row);
        form.add(peopleField, 1, row++);

        form.add(new Label("Jumlah Malam:"), 0, row);
        form.add(nightsField, 1, row++);

        form.add(new Label("Anggaran (Rp):"), 0, row);
        form.add(budgetField, 1, row++);

        form.add(new Label("Opsi Perjalanan:"), 0, row);
        form.add(roundTripCheck, 1, row++);

        form.add(new Label("Preferensi Aktivitas:"), 0, row);
        form.add(prefPane, 1, row++);

        Button createBtn = new Button("Buat Rencana Baru");
        createBtn.setStyle("-fx-background-color: #2563eb; -fx-text-fill: white; -fx-font-weight: bold;");
        createBtn.setOnAction(e -> handleCreatePlan());
        form.add(createBtn, 1, row);

        VBox leftBox = new VBox(8, UiHelper.sectionTitle("Form Buat Rencana"), form);
        leftBox.setPadding(new Insets(12));
        HBox.setHgrow(leftBox, Priority.ALWAYS);

        // Panel kanan: daftar rencana tersimpan (ListView)
        plansListView = new ListView<>();
        plansListView.setPrefWidth(330);
        plansListView.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(TripPlan item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    String destName = (item.getDestination() != null) ? item.getDestination().getCity() : "-";
                    setText(item.getId() + " | " + destName
                            + " (" + item.getPeople() + " org, " + item.getNights() + " mlm)"
                            + " [" + item.getStatus() + "]");
                }
            }
        });

        Button selectPlanBtn = new Button("Jadikan Rencana Aktif");
        selectPlanBtn.setOnAction(e -> {
            TripPlan selected = plansListView.getSelectionModel().getSelectedItem();
            if (selected == null) {
                UiHelper.showWarning("Pilih Rencana", "Silakan pilih salah satu rencana dari daftar.");
                return;
            }
            context.setActivePlan(selected);
            UiHelper.showInfo("Rencana Aktif", "Rencana " + selected.getId() + " sekarang aktif.");
        });

        VBox rightBox = new VBox(10,
                UiHelper.sectionTitle("Daftar Rencana Tersimpan"),
                plansListView,
                selectPlanBtn);
        rightBox.setPadding(new Insets(12));
        VBox.setVgrow(plansListView, Priority.ALWAYS);

        refreshPlansList();

        HBox root = new HBox(16, leftBox, rightBox);
        root.setPadding(new Insets(10));
        return root;
    }

    /** Memfilter transportasi & akomodasi sesuai kota destinasi terpilih */
    private void updateTransportAndAccomOptions() {
        Destination dest = destinationCombo.getValue();
        if (dest == null) {
            transportCombo.setItems(FXCollections.observableArrayList());
            accomCombo.setItems(FXCollections.observableArrayList());
            return;
        }
        String city = dest.getCity();
        List<Transportation> filteredT = context.getPlanner().getTransportCatalog().stream()
                .filter(t -> t.getDestination() != null && t.getDestination().equalsIgnoreCase(city))
                .collect(Collectors.toList());
        List<Accommodation> filteredA = context.getPlanner().getAccomCatalog().stream()
                .filter(a -> a.getCity() != null && a.getCity().equalsIgnoreCase(city))
                .collect(Collectors.toList());

        transportCombo.setItems(FXCollections.observableArrayList(filteredT));
        accomCombo.setItems(FXCollections.observableArrayList(filteredA));

        if (!filteredT.isEmpty()) transportCombo.getSelectionModel().selectFirst();
        if (!filteredA.isEmpty()) accomCombo.getSelectionModel().selectFirst();
    }

    /** Menangani pembuatan rencana baru dan menampilkan error di Alert bila gagal */
    private void handleCreatePlan() {
        try {
            String travelerName = travelerField.getText() == null ? "" : travelerField.getText().trim();
            if (travelerName.isEmpty()) {
                throw new InvalidPlanException("Nama traveler tidak boleh kosong.");
            }
            Traveler traveler = new Traveler("T-" + (context.getPlanner().getPlans().size() + 1), travelerName);
            for (CheckBox cb : prefChecks) {
                if (cb.isSelected()) {
                    traveler.addPreference(cb.getText());
                }
            }

            int people = Integer.parseInt(peopleField.getText().trim());
            int nights = Integer.parseInt(nightsField.getText().trim());
            double budget = Double.parseDouble(budgetField.getText().trim());

            TripPlan created = context.getPlanner().createPlan(
                    null,
                    traveler,
                    destinationCombo.getValue(),
                    transportCombo.getValue(),
                    accomCombo.getValue(),
                    budget,
                    people,
                    nights,
                    roundTripCheck.isSelected()
            );

            context.saveAllPlans();
            context.setActivePlan(created);
            UiHelper.showInfo("Berhasil",
                    "Rencana " + created.getId() + " berhasil dibuat dan disimpan sebagai DRAFT.");
        } catch (NumberFormatException ex) {
            UiHelper.showError("Input Angka Tidak Valid",
                    "Jumlah orang, jumlah malam, dan anggaran harus berupa angka yang valid.");
        } catch (InvalidPlanException | IllegalArgumentException ex) {
            UiHelper.showError("Rencana Tidak Valid", ex.getMessage());
        } catch (Exception ex) {
            UiHelper.showError("Gagal Membuat Rencana", ex.getMessage());
        }
    }

    private void refreshPlansList() {
        if (plansListView == null) return;
        plansListView.setItems(FXCollections.observableArrayList(context.getPlanner().getPlans()));
        if (context.getActivePlan() != null) {
            plansListView.getSelectionModel().select(context.getActivePlan());
        }
    }
}
