package travelplanner.repository;

import com.google.gson.*;
import com.google.gson.reflect.TypeToken;
import travelplanner.model.*;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Mengelola persistensi data rencana perjalanan dan katalog ke/dari file JSON menggunakan Gson.
 * Menerapkan konsep PBO:
 *  - Polymorphism & Abstraction : menggunakan TypeAdapter (JsonDeserializer & JsonSerializer)
 *                                 berbasis field "type" agar kelas abstract Transportation dan
 *                                 Accommodation dapat di-serialize dan di-deserialize ke subclass konkretnya.
 *  - Encapsulation              : detail parsing JSON dan manajemen path file tersembunyi di repository.
 */
public class PlanRepository {

    private static final String DEFAULT_PLANS_FILE = "data/plans.json";
    private static final String DEFAULT_SEED_FILE  = "data/seed.json";
    private static final String TYPE_FIELD         = "type";

    private final Path plansPath;
    private final Path seedPath;
    private final Gson gson;

    public PlanRepository() {
        this(DEFAULT_PLANS_FILE, DEFAULT_SEED_FILE);
    }

    /** Konstruktor overload untuk memudahkan pengujian dengan path file kustom */
    public PlanRepository(String plansFilePath, String seedFilePath) {
        if (plansFilePath == null || plansFilePath.isBlank()) {
            throw new IllegalArgumentException("Path plansFile tidak boleh kosong.");
        }
        if (seedFilePath == null || seedFilePath.isBlank()) {
            throw new IllegalArgumentException("Path seedFile tidak boleh kosong.");
        }
        this.plansPath = Paths.get(plansFilePath);
        this.seedPath  = Paths.get(seedFilePath);
        this.gson      = buildGson();
    }

    /** Membentuk instance Gson lengkap dengan adapter untuk kelas abstract dan LocalDateTime */
    private Gson buildGson() {
        return new GsonBuilder()
                .setPrettyPrinting()
                .registerTypeAdapter(Transportation.class, new TransportationAdapter())
                .registerTypeAdapter(Accommodation.class, new AccommodationAdapter())
                .registerTypeAdapter(LocalDateTime.class, new LocalDateTimeAdapter())
                .create();
    }

    /**
     * Menyimpan daftar rencana perjalanan ke file JSON (data/plans.json).
     */
    public void savePlans(List<TripPlan> plans) {
        if (plans == null) {
            throw new IllegalArgumentException("Daftar rencana tidak boleh null.");
        }
        try {
            Path parent = plansPath.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            try (Writer writer = Files.newBufferedWriter(plansPath, StandardCharsets.UTF_8)) {
                gson.toJson(plans, writer);
            }
        } catch (IOException e) {
            throw new IllegalStateException("Gagal menyimpan rencana ke " + plansPath, e);
        }
    }

    /**
     * Memuat daftar rencana perjalanan dari data/plans.json.
     * Jika file belum ada, melakukan fallback memuat rencana awal dari data/seed.json.
     *
     * @return daftar TripPlan (tidak pernah null)
     */
    public List<TripPlan> loadPlans() {
        if (Files.exists(plansPath)) {
            try (Reader reader = Files.newBufferedReader(plansPath, StandardCharsets.UTF_8)) {
                Type listType = new TypeToken<List<TripPlan>>() {}.getType();
                List<TripPlan> loaded = gson.fromJson(reader, listType);
                return (loaded != null) ? loaded : new ArrayList<>();
            } catch (IOException e) {
                throw new IllegalStateException("Gagal membaca rencana dari " + plansPath, e);
            }
        }

        // Fallback ke seed.json jika plans.json belum dibuat
        if (Files.exists(seedPath)) {
            CatalogData seed = loadCatalog();
            return (seed.getPlans() != null) ? seed.getPlans() : new ArrayList<>();
        }
        return new ArrayList<>();
    }

    /**
     * Memuat data katalog awal (destinasi, transportasi, akomodasi, traveler, rencana contoh)
     * dari data/seed.json.
     *
     * @return objek CatalogData yang terisi lengkap
     */
    public CatalogData loadCatalog() {
        if (!Files.exists(seedPath)) {
            throw new IllegalStateException("File seed tidak ditemukan: " + seedPath);
        }
        try (Reader reader = Files.newBufferedReader(seedPath, StandardCharsets.UTF_8)) {
            CatalogData data = gson.fromJson(reader, CatalogData.class);
            if (data == null) {
                throw new IllegalStateException("Isi file seed kosong: " + seedPath);
            }
            return data;
        } catch (IOException e) {
            throw new IllegalStateException("Gagal membaca katalog dari " + seedPath, e);
        }
    }

    /**
     * DTO penampung seluruh isi katalog dari data/seed.json.
     */
    public static class CatalogData {
        private List<Destination> destinations = new ArrayList<>();
        private List<Transportation> transportations = new ArrayList<>();
        private List<Accommodation> accommodations = new ArrayList<>();
        private List<Traveler> travelers = new ArrayList<>();
        private List<TripPlan> plans = new ArrayList<>();

        public List<Destination> getDestinations() { return destinations; }
        public void setDestinations(List<Destination> destinations) { this.destinations = destinations; }

        public List<Transportation> getTransportations() { return transportations; }
        public void setTransportations(List<Transportation> transportations) { this.transportations = transportations; }

        public List<Accommodation> getAccommodations() { return accommodations; }
        public void setAccommodations(List<Accommodation> accommodations) { this.accommodations = accommodations; }

        public List<Traveler> getTravelers() { return travelers; }
        public void setTravelers(List<Traveler> travelers) { this.travelers = travelers; }

        public List<TripPlan> getPlans() { return plans; }
        public void setPlans(List<TripPlan> plans) { this.plans = plans; }
    }

    /**
     * Adapter Gson untuk kelas abstract Transportation berdasarkan field "type"
     * ("Flight", "Train", atau "Bus").
     */
    private static class TransportationAdapter
            implements JsonSerializer<Transportation>, JsonDeserializer<Transportation> {

        @Override
        public JsonElement serialize(Transportation src, Type typeOfSrc, JsonSerializationContext context) {
            // Serialize menggunakan tipe konkret subclass agar tidak memicu rekursi
            JsonObject obj = context.serialize(src, src.getClass()).getAsJsonObject();
            obj.addProperty(TYPE_FIELD, src.getClass().getSimpleName());
            return obj;
        }

        @Override
        public Transportation deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context)
                throws JsonParseException {
            JsonObject obj = json.getAsJsonObject();
            JsonElement typeEl = obj.get(TYPE_FIELD);
            if (typeEl == null || typeEl.isJsonNull()) {
                throw new JsonParseException("Field 'type' tidak ditemukan pada data Transportation.");
            }
            String type = typeEl.getAsString().trim().toLowerCase();
            return switch (type) {
                case "flight" -> context.deserialize(obj, Flight.class);
                case "train"  -> context.deserialize(obj, Train.class);
                case "bus"    -> context.deserialize(obj, Bus.class);
                default -> throw new JsonParseException("Tipe Transportation tidak dikenal: " + typeEl.getAsString());
            };
        }
    }

    /**
     * Adapter Gson untuk kelas abstract Accommodation berdasarkan field "type"
     * ("Hotel" atau "Hostel").
     */
    private static class AccommodationAdapter
            implements JsonSerializer<Accommodation>, JsonDeserializer<Accommodation> {

        @Override
        public JsonElement serialize(Accommodation src, Type typeOfSrc, JsonSerializationContext context) {
            JsonObject obj = context.serialize(src, src.getClass()).getAsJsonObject();
            obj.addProperty(TYPE_FIELD, src.getClass().getSimpleName());
            return obj;
        }

        @Override
        public Accommodation deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context)
                throws JsonParseException {
            JsonObject obj = json.getAsJsonObject();
            JsonElement typeEl = obj.get(TYPE_FIELD);
            if (typeEl == null || typeEl.isJsonNull()) {
                throw new JsonParseException("Field 'type' tidak ditemukan pada data Accommodation.");
            }
            String type = typeEl.getAsString().trim().toLowerCase();
            return switch (type) {
                case "hotel"  -> context.deserialize(obj, Hotel.class);
                case "hostel" -> context.deserialize(obj, Hostel.class);
                default -> throw new JsonParseException("Tipe Accommodation tidak dikenal: " + typeEl.getAsString());
            };
        }
    }

    /**
     * Adapter Gson untuk java.time.LocalDateTime dalam format ISO-8601
     * agar kompatibel dengan Java 17+ tanpa akses refleksi internal JDK.
     */
    private static class LocalDateTimeAdapter
            implements JsonSerializer<LocalDateTime>, JsonDeserializer<LocalDateTime> {

        private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

        @Override
        public JsonElement serialize(LocalDateTime src, Type typeOfSrc, JsonSerializationContext context) {
            return new JsonPrimitive(FORMATTER.format(src));
        }

        @Override
        public LocalDateTime deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context)
                throws JsonParseException {
            return LocalDateTime.parse(json.getAsString(), FORMATTER);
        }
    }
}
