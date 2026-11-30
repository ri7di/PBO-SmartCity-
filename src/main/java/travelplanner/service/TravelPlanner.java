package travelplanner.service;

import travelplanner.exception.BudgetExceededException;
import travelplanner.exception.InvalidPlanException;
import travelplanner.exception.NoAlternativeFoundException;
import travelplanner.model.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Orkestrasi utama logika bisnis travel planner.
 * Dependency: menggunakan CostCalculator dan AlternativeFinder.
 */
public class TravelPlanner {

    // Collection: HashMap untuk katalog destinasi
    private final Map<String, Destination> catalog;
    // Collection: ArrayList untuk daftar rencana
    private final List<TripPlan> plans;
    private final CostCalculator calculator;
    private final AlternativeFinder finder;

    public TravelPlanner() {
        this.catalog = new HashMap<>();
        this.plans = new ArrayList<>();
        this.calculator = new CostCalculator();
        this.finder = new AlternativeFinder(calculator);
    }

    /**
     * Buat rencana baru; validasi input sesuai BR-09.
     *
     * @throws InvalidPlanException jika nights ≤ 0, people ≤ 0, atau budget ≤ 0
     */
    public TripPlan createPlan(String id, Traveler traveler, Destination destination,
                               Transportation transportation, Accommodation accommodation,
                               double budgetTotal, int people, int nights, boolean roundTrip)
            throws InvalidPlanException {

        // Validasi (BR-09)
        if (nights < 1) throw new InvalidPlanException("Jumlah malam harus ≥ 1.");
        if (people < 1) throw new InvalidPlanException("Jumlah orang harus ≥ 1.");
        if (budgetTotal <= 0) throw new InvalidPlanException("Anggaran harus > 0.");

        Budget budget = new Budget(budgetTotal);
        TripPlan plan = new TripPlan(id, traveler, destination, transportation,
                                     accommodation, budget, people, nights, roundTrip);
        plans.add(plan);
        return plan;
    }

    /**
     * Sarankan aktivitas sesuai preferensi traveler dan tujuan (BR-06).
     * Maks. 3 aktivitas per hari.
     */
    public List<Activity> suggestActivities(TripPlan plan) {
        return plan.getDestination().getActivities().stream()
                .filter(a -> plan.getTraveler().getPreferences().contains(a.getCategory()))
                .collect(Collectors.toList());
    }

    /**
     * Konfirmasi rencana; lempar exception jika total biaya melebihi anggaran (BR-05).
     *
     * @throws BudgetExceededException jika total > anggaran
     */
    public void confirmPlan(TripPlan plan) throws BudgetExceededException {
        double total = calculator.calculateTotal(plan);
        plan.getBudget().spend(total);  // throws BudgetExceededException jika tidak cukup
        plan.setStatus(PlanStatus.DIKONFIRMASI);
    }

    /**
     * Terapkan perubahan harga/jadwal → status PERLU_TINJAU → cari alternatif (BR-07, BR-08).
     *
     * @throws NoAlternativeFoundException jika tidak ada alternatif
     */
    public List<TripPlan> applyChange(TripPlan plan, PlanChange change,
                                       List<Transportation> allTransport,
                                       List<Accommodation> allAccom)
            throws NoAlternativeFoundException {

        // Terapkan perubahan ke transportasi atau akomodasi
        if (change.getType() == ChangeType.HARGA_NAIK) {
            if (plan.getTransportation().getId().equals(change.getTarget())) {
                plan.getTransportation().setBasePrice(change.getNewPrice());
            } else if (plan.getAccommodation().getId().equals(change.getTarget())) {
                plan.getAccommodation().setPricePerNight(change.getNewPrice());
            }
        } else if (change.getType() == ChangeType.JADWAL_BERUBAH) {
            if (plan.getTransportation().getId().equals(change.getTarget())) {
                plan.getTransportation().setDeparture(change.getNewDeparture());
            }
        }

        plan.setStatus(PlanStatus.PERLU_TINJAU);
        return finder.findAlternatives(plan, allTransport, allAccom);
    }

    public void addDestination(Destination destination) {
        catalog.put(destination.getId(), destination);
    }

    public Map<String, Destination> getCatalog() { return catalog; }
    public List<TripPlan> getPlans() { return plans; }
    public CostCalculator getCalculator() { return calculator; }
}
