package travelplanner.model;

/**
 * Aktivitas wisata dalam suatu destinasi.
 * Kategori: ALAM, BUDAYA, KULINER, BELANJA, PETUALANGAN.
 */
public class Activity {

    private String id;
    private String name;
    private String category;
    private double price;           // per orang
    private int durationHours;

    public Activity() {}

    public Activity(String id, String name, String category,
                    double price, int durationHours) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.price = price;
        this.durationHours = durationHours;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public int getDurationHours() { return durationHours; }
    public void setDurationHours(int durationHours) { this.durationHours = durationHours; }
}
