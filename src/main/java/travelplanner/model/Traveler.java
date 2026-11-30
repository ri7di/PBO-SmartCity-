package travelplanner.model;

import java.util.HashSet;
import java.util.Set;

/**
 * Merepresentasikan pengguna (traveler) aplikasi.
 * preferences menggunakan HashSet (Collection).
 */
public class Traveler {

    private String id;
    private String name;
    // Collection: HashSet untuk kategori aktivitas yang disukai
    private Set<String> preferences;

    public Traveler() {
        this.preferences = new HashSet<>();
    }

    public Traveler(String id, String name) {
        this.id = id;
        this.name = name;
        this.preferences = new HashSet<>();
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public Set<String> getPreferences() { return preferences; }
    public void setPreferences(Set<String> preferences) { this.preferences = preferences; }

    public void addPreference(String category) { this.preferences.add(category); }
}
