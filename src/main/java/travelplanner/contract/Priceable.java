package travelplanner.contract;

/**
 * Kontrak (interface) untuk semua entitas yang memiliki biaya.
 * Menerapkan konsep PBO: Abstraction dan Polymorphism.
 */
public interface Priceable {
    double calculateCost(int people, int nights);
}
