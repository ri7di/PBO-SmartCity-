package travelplanner.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Destinasi wisata. Memiliki daftar aktivitas (Aggregation).
 */
public class Destination {

    private String id;
    private String name;
    private String city;
    // Aggregation: Destination memiliki Activity, namun Activity bisa berdiri sendiri
    private List<Activity> activities;

    public Destination() {
        this.activities = new ArrayList<>();
    }

    public Destination(String id, String name, String city) {
        this.id = id;
        this.name = name;
        this.city = city;
        this.activities = new ArrayList<>();
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public List<Activity> getActivities() { return activities; }
    public void setActivities(List<Activity> activities) { this.activities = activities; }

    public void addActivity(Activity activity) { this.activities.add(activity); }
}
