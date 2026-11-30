package travelplanner.repository;

import travelplanner.model.TripPlan;

import java.util.ArrayList;
import java.util.List;

/**
 * Mengelola persistensi data rencana perjalanan ke/dari JSON.
 * Data disimpan di folder data/; jika tidak ada, muat data/seed.json.
 * (Implementasi lengkap dengan Gson akan diisi pada modul berikutnya.)
 */
public class PlanRepository {

    private static final String DATA_DIR = "data/";
    private static final String PLANS_FILE = DATA_DIR + "plans.json";
    private static final String SEED_FILE  = DATA_DIR + "seed.json";

    /** Simpan daftar rencana ke file JSON */
    public void savePlans(List<TripPlan> plans) {
        // TODO: implementasi Gson serialization
    }

    /** Muat daftar rencana dari file JSON; fallback ke seed.json */
    public List<TripPlan> loadPlans() {
        // TODO: implementasi Gson deserialization
        return new ArrayList<>();
    }

    /** Muat katalog destinasi, transportasi, akomodasi dari seed.json */
    public Object loadCatalog() {
        // TODO: implementasi Gson deserialization dengan type adapter
        return null;
    }
}
