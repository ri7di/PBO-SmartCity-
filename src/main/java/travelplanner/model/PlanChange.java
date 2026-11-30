package travelplanner.model;

import java.time.LocalDateTime;

/**
 * Merepresentasikan perubahan harga atau jadwal (BR-07).
 * Digunakan untuk memicu pembaruan status rencana menjadi PERLU_TINJAU.
 */
public class PlanChange {

    private ChangeType type;
    private String target;              // id transportasi atau akomodasi
    private double newPrice;
    private LocalDateTime newDeparture;

    public PlanChange() {}

    public PlanChange(ChangeType type, String target, double newPrice) {
        this.type = type;
        this.target = target;
        this.newPrice = newPrice;
    }

    public PlanChange(ChangeType type, String target, LocalDateTime newDeparture) {
        this.type = type;
        this.target = target;
        this.newDeparture = newDeparture;
    }

    public ChangeType getType() { return type; }
    public void setType(ChangeType type) { this.type = type; }

    public String getTarget() { return target; }
    public void setTarget(String target) { this.target = target; }

    public double getNewPrice() { return newPrice; }
    public void setNewPrice(double newPrice) { this.newPrice = newPrice; }

    public LocalDateTime getNewDeparture() { return newDeparture; }
    public void setNewDeparture(LocalDateTime newDeparture) { this.newDeparture = newDeparture; }
}
