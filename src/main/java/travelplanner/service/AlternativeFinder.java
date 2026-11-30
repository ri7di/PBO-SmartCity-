package travelplanner.service;

import travelplanner.exception.NoAlternativeFoundException;
import travelplanner.model.*;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Mencari rencana alternatif saat harga/jadwal berubah (BR-08).
 * Dependency: menggunakan CostCalculator untuk menghitung biaya setiap kombinasi.
 */
public class AlternativeFinder {

    private final CostCalculator calculator;

    public AlternativeFinder(CostCalculator calculator) {
        this.calculator = calculator;
    }

    /**
     * Cari alternatif dengan tujuan sama, total biaya ≤ anggaran,
     * diurutkan dari biaya terendah (BR-08).
     *
     * @throws NoAlternativeFoundException jika tidak ada alternatif yang memenuhi syarat
     */
    public List<TripPlan> findAlternatives(TripPlan original,
                                           List<Transportation> transportOptions,
                                           List<Accommodation> accomOptions)
            throws NoAlternativeFoundException {

        List<TripPlan> alternatives = new ArrayList<>();

        for (Transportation t : transportOptions) {
            for (Accommodation a : accomOptions) {
                TripPlan candidate = buildCandidate(original, t, a);
                double cost = calculator.calculateTotal(candidate);
                if (cost <= original.getBudget().getTotal()) {
                    alternatives.add(candidate);
                }
            }
        }

        if (alternatives.isEmpty()) {
            throw new NoAlternativeFoundException(
                "Tidak ada alternatif rencana dalam anggaran Rp " + original.getBudget().getTotal());
        }

        // Urut dari biaya terendah menggunakan Comparator (Collection + Lambda)
        alternatives.sort(Comparator.comparingDouble(calculator::calculateTotal));
        return alternatives;
    }

    private TripPlan buildCandidate(TripPlan original,
                                    Transportation t, Accommodation a) {
        TripPlan candidate = new TripPlan();
        candidate.setId(original.getId() + "-alt");
        candidate.setTraveler(original.getTraveler());
        candidate.setDestination(original.getDestination());
        candidate.setTransportation(t);
        candidate.setAccommodation(a);
        candidate.setBudget(original.getBudget());
        candidate.setPeople(original.getPeople());
        candidate.setNights(original.getNights());
        candidate.setRoundTrip(original.isRoundTrip());
        candidate.setDays(original.getDays());
        candidate.setStatus(PlanStatus.DRAFT);
        return candidate;
    }
}
