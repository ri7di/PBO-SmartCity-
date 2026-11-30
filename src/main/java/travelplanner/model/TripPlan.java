package travelplanner.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Rencana perjalanan lengkap milik seorang Traveler.
 *
 * Relasi PBO:
 *  - Association : ke Traveler, Destination, Transportation, Accommodation
 *  - Composition : TripPlan memiliki ItineraryDay[] dan Budget (tidak bisa berdiri sendiri)
 */
public class TripPlan {

    private String id;
    // Association: TripPlan bergantung pada objek-objek di bawah
    private Traveler traveler;
    private Destination destination;
    private Transportation transportation;
    private Accommodation accommodation;
    // Composition: Budget dan ItineraryDay dibuat dan dihancurkan bersama TripPlan
    private Budget budget;
    private int people;
    private int nights;
    private boolean roundTrip;
    private List<ItineraryDay> days;    // Composition
    private PlanStatus status;

    public TripPlan() {
        this.days = new ArrayList<>();
        this.status = PlanStatus.DRAFT;
    }

    public TripPlan(String id, Traveler traveler, Destination destination,
                    Transportation transportation, Accommodation accommodation,
                    Budget budget, int people, int nights, boolean roundTrip) {
        this.id = id;
        this.traveler = traveler;
        this.destination = destination;
        this.transportation = transportation;
        this.accommodation = accommodation;
        this.budget = budget;
        this.people = people;
        this.nights = nights;
        this.roundTrip = roundTrip;
        this.days = new ArrayList<>();
        this.status = PlanStatus.DRAFT;
    }

    // --- Getter & Setter ---
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public Traveler getTraveler() { return traveler; }
    public void setTraveler(Traveler traveler) { this.traveler = traveler; }

    public Destination getDestination() { return destination; }
    public void setDestination(Destination destination) { this.destination = destination; }

    public Transportation getTransportation() { return transportation; }
    public void setTransportation(Transportation transportation) { this.transportation = transportation; }

    public Accommodation getAccommodation() { return accommodation; }
    public void setAccommodation(Accommodation accommodation) { this.accommodation = accommodation; }

    public Budget getBudget() { return budget; }
    public void setBudget(Budget budget) { this.budget = budget; }

    public int getPeople() { return people; }
    public void setPeople(int people) { this.people = people; }

    public int getNights() { return nights; }
    public void setNights(int nights) { this.nights = nights; }

    public boolean isRoundTrip() { return roundTrip; }
    public void setRoundTrip(boolean roundTrip) { this.roundTrip = roundTrip; }

    public List<ItineraryDay> getDays() { return days; }
    public void setDays(List<ItineraryDay> days) { this.days = days; }

    public PlanStatus getStatus() { return status; }
    public void setStatus(PlanStatus status) { this.status = status; }

    public void addDay(ItineraryDay day) { this.days.add(day); }
}
