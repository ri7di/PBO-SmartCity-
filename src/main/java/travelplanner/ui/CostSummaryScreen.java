package travelplanner.ui;

import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import travelplanner.exception.BudgetExceededException;
import travelplanner.model.TripPlan;
import travelplanner.service.CostCalculator;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Tab 3: Ringkasan rincian biaya, pemantauan sisa anggaran, dan konfirmasi rencana.
 * Menggunakan TableView dan Alert untuk menangani BudgetExceededException.
 */
public class CostSummaryScreen {

    private final PlannerContext context;

    private Label summaryHeaderLabel;
    private Label statusLabel;
    private Label remainingLabel;
    private TableView<CostRow> costTable;

    public CostSummaryScreen(PlannerContext context) {
        this.context = context;
        context.addRefreshListener(this::refreshView);
    }

    /** Membangun layout Tab "Ringkasan Biaya" secara manual (tanpa FXML) */
    public Node buildView() {
        summaryHeaderLabel = new Label();
        summaryHeaderLabel.setStyle("-fx-font-weight: bold;");

        statusLabel = new Label();
        remainingLabel = new Label();
        remainingLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: bold;");

        costTable = new TableView<>();
        costTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<CostRow, String> compCol = new TableColumn<>("Komponen Biaya");
        compCol.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().component));

        TableColumn<CostRow, String> detailCol = new TableColumn<>("Keterangan");
        detailCol.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().detail));

        TableColumn<CostRow, String> amountCol = new TableColumn<>("Nominal");
        amountCol.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().amountText));

        costTable.getColumns().addAll(List.of(compCol, detailCol, amountCol));

        Button confirmBtn = new Button("Konfirmasi Rencana");
        confirmBtn.setStyle("-fx-background-color: #2563eb; -fx-text-fill: white; -fx-font-weight: bold;");
        confirmBtn.setOnAction(e -> handleConfirmPlan());

        HBox footer = new HBox(16, remainingLabel, confirmBtn);
        footer.setPadding(new Insets(8, 0, 0, 0));

        VBox root = new VBox(10,
                UiHelper.sectionTitle("Ringkasan Biaya & Anggaran"),
                summaryHeaderLabel,
                statusLabel,
                costTable,
                footer);
        root.setPadding(new Insets(16));
        VBox.setVgrow(costTable, Priority.ALWAYS);

        refreshView();
        return root;
    }

    /** Memproses konfirmasi rencana dan menampilkan BudgetExceededException di Alert */
    private void handleConfirmPlan() {
        TripPlan plan = context.getActivePlan();
        if (plan == null) {
            UiHelper.showWarning("Belum Ada Rencana", "Buat atau pilih rencana perjalanan terlebih dahulu.");
            return;
        }
        try {
            context.getPlanner().confirmPlan(plan);
            context.saveAllPlans();
            context.notifyRefresh();
            UiHelper.showInfo("Rencana Dikonfirmasi",
                    "Rencana " + plan.getId() + " berhasil dikonfirmasi!\nSisa anggaran: "
                    + UiHelper.formatRupiah(plan.getBudget().getRemaining()));
        } catch (BudgetExceededException ex) {
            // Exception Handling di UI: tampilkan Alert tanpa membuat aplikasi crash
            UiHelper.showError("Anggaran Terlampaui (BR-05)", ex.getMessage());
        } catch (Exception ex) {
            UiHelper.showError("Gagal Konfirmasi", ex.getMessage());
        }
    }

    private void refreshView() {
        if (costTable == null) return;
        TripPlan plan = context.getActivePlan();
        if (plan == null) {
            summaryHeaderLabel.setText("Belum ada rencana aktif.");
            statusLabel.setText("-");
            remainingLabel.setText("Sisa Anggaran: -");
            costTable.setItems(FXCollections.observableArrayList());
            return;
        }

        String destName = (plan.getDestination() != null) ? plan.getDestination().getName() : "-";
        summaryHeaderLabel.setText("Rencana " + plan.getId() + " | " + destName
                + " | " + plan.getPeople() + " orang, " + plan.getNights() + " malam"
                + (plan.isRoundTrip() ? " (Pulang-Pergi)" : " (Sekali Jalan)"));
        statusLabel.setText("Status Rencana: " + plan.getStatus()
                + " | Anggaran Total: " + UiHelper.formatRupiah(plan.getBudget().getTotal()));

        CostCalculator calc = context.getPlanner().getCalculator();
        Map<String, Double> breakdown = calc.calculateBreakdown(plan);
        double total = calc.calculateTotal(plan);
        double remaining = plan.getBudget().getTotal() - total;

        List<CostRow> rows = new ArrayList<>();
        rows.add(new CostRow(
                "Transportasi",
                plan.getTransportation() != null ? plan.getTransportation().getDescription() : "-",
                UiHelper.formatRupiah(breakdown.getOrDefault(CostCalculator.KEY_TRANSPORT, 0.0))));
        rows.add(new CostRow(
                "Akomodasi",
                plan.getAccommodation() != null ? plan.getAccommodation().getDescription() : "-",
                UiHelper.formatRupiah(breakdown.getOrDefault(CostCalculator.KEY_ACCOMMODATION, 0.0))));
        rows.add(new CostRow(
                "Aktivitas",
                plan.getDays().size() + " hari itinerari",
                UiHelper.formatRupiah(breakdown.getOrDefault(CostCalculator.KEY_ACTIVITY, 0.0))));
        rows.add(new CostRow(
                "TOTAL BIAYA",
                "Transportasi + Akomodasi + Aktivitas",
                UiHelper.formatRupiah(total)));

        costTable.setItems(FXCollections.observableArrayList(rows));

        if (remaining >= 0) {
            remainingLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #15803d;");
            remainingLabel.setText("Estimasi Sisa Anggaran: " + UiHelper.formatRupiah(remaining));
        } else {
            remainingLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #dc2626;");
            remainingLabel.setText("Melebihi Anggaran Sebesar: " + UiHelper.formatRupiah(Math.abs(remaining)));
        }
    }

    /** Baris data sederhana untuk TableView ringkasan biaya */
    private static class CostRow {
        final String component;
        final String detail;
        final String amountText;

        CostRow(String component, String detail, String amountText) {
            this.component = component;
            this.detail = detail;
            this.amountText = amountText;
        }
    }
}
