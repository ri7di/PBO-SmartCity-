package travelplanner.service;

import travelplanner.model.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Menghitung total dan rincian biaya sebuah TripPlan (BR-01 s.d. BR-04).
 * Dependency: digunakan oleh TravelPlanner dan AlternativeFinder.
 */
public class CostCalculator {

    /**
     * Hitung total biaya = transportasi + akomodasi + aktivitas (BR-01).
     */
    public double calculateTotal(TripPlan plan) {
        Map<String, Double> breakdown = calculateBreakdown(plan);
        return breakdown.values().stream().mapToDouble(Double::doubleValue).sum();
    }

    /**
     * Hitung rincian biaya per komponen.
     * Pulang-pergi: biaya transportasi dikali 2 (BR-02).
     */
    public Map<String, Double> calculateBreakdown(TripPlan plan) {
        Map<String, Double> breakdown = new HashMap<>();

        // Biaya transportasi (BR-02)
        double transportCost = plan.getTransportation()
                .calculateCost(plan.getPeople(), plan.getNights());
        if (plan.isRoundTrip()) transportCost *= 2;
        breakdown.put("transportasi", transportCost);

        // Biaya akomodasi (BR-03)
        double accomCost = plan.getAccommodation()
                .calculateCost(plan.getPeople(), plan.getNights());
        breakdown.put("akomodasi", accomCost);

        // Biaya aktivitas (BR-04): jumlah semua aktivitas di semua hari
        double activityCost = 0;
        for (ItineraryDay day : plan.getDays()) {
            for (Activity act : day.getActivities()) {
                activityCost += act.getPrice() * plan.getPeople();
            }
        }
        breakdown.put("aktivitas", activityCost);

        return breakdown;
    }
}
