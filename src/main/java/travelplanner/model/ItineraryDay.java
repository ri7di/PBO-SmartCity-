package travelplanner.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Rencana aktivitas untuk satu hari perjalanan.
 * Aggregation dengan Activity (maks. 3 aktivitas per hari, BR-06).
 * Composition dengan TripPlan.
 */
public class ItineraryDay {

    private static final int MAX_ACTIVITIES = 3;

    private int dayNumber;
    // Aggregation: ItineraryDay mengacu pada Activity yang sudah ada
    private List<Activity> activities;

    public ItineraryDay() {
        this.activities = new ArrayList<>();
    }

    public ItineraryDay(int dayNumber) {
        this.dayNumber = dayNumber;
        this.activities = new ArrayList<>();
    }

    /** Tambah aktivitas; abaikan jika sudah mencapai batas 3 aktivitas */
    public void addActivity(Activity activity) {
        if (activities.size() < MAX_ACTIVITIES) {
            activities.add(activity);
        }
    }

    public int getDayNumber() { return dayNumber; }
    public void setDayNumber(int dayNumber) { this.dayNumber = dayNumber; }

    public List<Activity> getActivities() { return activities; }
    public void setActivities(List<Activity> activities) { this.activities = activities; }
}
