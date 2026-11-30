package travelplanner.model;

import travelplanner.exception.BudgetExceededException;

/**
 * Mengelola anggaran perjalanan.
 * Composition: Budget adalah bagian dari TripPlan, tidak bisa berdiri sendiri.
 * Encapsulation: spend() menjaga konsistensi atribut spent.
 */
public class Budget {

    private double total;
    private double spent;

    public Budget() {}

    public Budget(double total) {
        this.total = total;
        this.spent = 0;
    }

    /** Cek apakah masih mampu membayar sejumlah amount */
    public boolean canAfford(double amount) {
        return (spent + amount) <= total;
    }

    /** Tambahkan pengeluaran; lempar exception jika melebihi anggaran */
    public void spend(double amount) throws BudgetExceededException {
        if (!canAfford(amount)) {
            throw new BudgetExceededException(
                "Anggaran tidak cukup. Sisa: " + getRemaining() + ", dibutuhkan: " + amount);
        }
        spent += amount;
    }

    public double getRemaining() { return total - spent; }

    public double getTotal() { return total; }
    public void setTotal(double total) { this.total = total; }

    public double getSpent() { return spent; }
    public void setSpent(double spent) { this.spent = spent; }
}
