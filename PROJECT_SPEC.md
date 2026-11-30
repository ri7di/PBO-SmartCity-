# PROJECT_SPEC – Smart Travel Planner and Budget Management (D20)

> Tempel file ini di awal setiap sesi AI coding. Jika ada konflik antara permintaan prompt dan file ini, ikuti file ini lalu beri tahu saya.

## 1. Ringkasan
Aplikasi perencanaan perjalanan berdasarkan destinasi, transportasi, akomodasi, durasi, preferensi aktivitas, dan anggaran. Aplikasi menghitung total biaya, memantau sisa anggaran, dan **memberikan alternatif rencana** saat jadwal atau biaya berubah.

Mata kuliah: Pemrograman Berorientasi Objek (UAS 2026/2027). Fokus penilaian: OOA, OOD, OOP, bukan tampilan.

## 2. Teknologi dan Konvensi
- Bahasa: Java 17, build tool Maven (`pom.xml` sama dengan proyek lain: Gson + JUnit 5).
- UI: JavaFX. 
- Penyimpanan: file JSON di `data/`.
- Root package: `travelplanner`
- Penamaan: kelas `PascalCase`, method/atribut `camelCase`, konstanta `UPPER_SNAKE_CASE`.
- Semua atribut `private`; akses lewat getter/setter.
- Uang memakai `double` dalam Rupiah (boleh diganti `BigDecimal` jika kelompok sanggup).
- Komentar singkat (Bahasa Indonesia) pada bagian yang menerapkan konsep PBO.
- Jangan menambah library di luar daftar tanpa konfirmasi.

## 3. Aktor
| Aktor | Peran |
|---|---|
| Traveler | Membuat rencana, memilih transportasi, akomodasi, dan aktivitas, memantau anggaran |
| Admin | Mengelola katalog destinasi, transportasi, akomodasi, dan aktivitas |
| Sistem (simulasi) | Memicu perubahan harga atau jadwal untuk menguji alternatif |

## 4. Aturan Bisnis
- **BR-01** Total biaya = biaya transportasi + biaya akomodasi + biaya seluruh aktivitas.
- **BR-02** Biaya transportasi = `harga × jumlahOrang` (pulang-pergi: dikali 2 jika `roundTrip = true`).
- **BR-03** Biaya akomodasi = `hargaPerMalam × jumlahMalam × jumlahKamar`, dengan `jumlahKamar = ceil(jumlahOrang / 2)`.
- **BR-04** Biaya aktivitas = `harga × jumlahOrang` per aktivitas.
- **BR-05** Total biaya tidak boleh melebihi anggaran; jika melebihi, rencana tidak dapat dikonfirmasi (`BudgetExceededException`).
- **BR-06** Aktivitas yang disarankan harus sesuai preferensi traveler (kategori) dan muat dalam durasi per hari (maks. 3 aktivitas per hari).
- **BR-07** Jika harga naik atau jadwal berubah, status rencana menjadi `PERLU_TINJAU` dan sistem mencari alternatif.
- **BR-08** Alternatif harus: tujuan sama, total biaya ≤ anggaran, diurutkan dari biaya terendah. Jika tidak ada, lempar `NoAlternativeFoundException`.
- **BR-09** Jumlah malam dan jumlah orang harus ≥ 1; anggaran harus > 0.

## 5. Kebutuhan
**Fungsional**
- FR-01 Kelola katalog destinasi, transportasi, akomodasi, dan aktivitas
- FR-02 Pilih transportasi
- FR-03 Pilih akomodasi
- FR-04 Atur durasi, jumlah orang, dan preferensi aktivitas
- FR-05 Susun itinerari per hari
- FR-06 Hitung total biaya
- FR-07 Pantau sisa anggaran
- FR-08 Buat alternatif rencana saat jadwal/biaya berubah

**Nonfungsional**
- NFR-01 Kinerja: perhitungan biaya dan pencarian alternatif < 2 detik
- NFR-02 Usability: antarmuka dapat dipakai tanpa pelatihan
- NFR-03 Keandalan: data rencana tersimpan dan input tidak valid tidak merusak data

## 6. Desain Kelas
Package: `model`, `contract`, `service`, `repository`, `exception`, `ui`.

### 6.1 `contract`
```
<<interface>> Priceable
  + calculateCost(int people, int nights): double
```

### 6.2 `model` – transportasi (Inheritance, Polymorphism, Abstraction)
```
<<abstract>> Transportation implements Priceable
  - id: String
  - name: String
  - origin: String
  - destination: String
  - basePrice: double            (per orang, sekali jalan)
  - departure: LocalDateTime
  + calculateCost(people, nights): double      <<abstract>>
  + getDescription(): String                   (boleh di-override)
  + getter/setter

Flight extends Transportation
  - airline: String
  - baggageFee: double
  biaya = (basePrice + baggageFee) * people

Train extends Transportation
  - travelClass: String          (EKONOMI, BISNIS, EKSEKUTIF)
  biaya = basePrice * people

Bus extends Transportation
  - operatorName: String
  biaya = basePrice * people * 0.9      (diskon grup, contoh)
```
> Pulang-pergi dikalikan 2 di `CostCalculator` (BR-02), bukan di subclass.

### 6.3 `model` – akomodasi
```
<<abstract>> Accommodation implements Priceable
  - id: String
  - name: String
  - city: String
  - pricePerNight: double
  - rating: double
  + calculateCost(people, nights): double      <<abstract>>
  + getter/setter

Hotel extends Accommodation
  - breakfastIncluded: boolean
  - breakfastFee: double
  rooms = ceil(people / 2)
  biaya = pricePerNight * nights * rooms
  jika breakfastIncluded = false, tambah breakfastFee * people * nights

Hostel extends Accommodation
  - bedPerRoom: int
  biaya = pricePerNight * nights * people       (harga per tempat tidur)
```

### 6.4 `model` – lainnya
```
Destination
  - id, name, city: String
  - activities: List<Activity>           (Aggregation)

Activity
  - id, name: String
  - category: String                      (ALAM, BUDAYA, KULINER, BELANJA, PETUALANGAN)
  - price: double                         (per orang)
  - durationHours: int

Traveler
  - id, name: String
  - preferences: Set<String>              (HashSet kategori)

Budget
  - total: double
  - spent: double
  + canAfford(double): boolean
  + spend(double): void                   throws BudgetExceededException
  + getRemaining(): double

ItineraryDay
  - dayNumber: int
  - activities: List<Activity>            (Aggregation, maks. 3)
  + addActivity(Activity): void

TripPlan
  - id: String
  - traveler: Traveler                    (Association)
  - destination: Destination              (Association)
  - transportation: Transportation
  - accommodation: Accommodation
  - budget: Budget
  - people: int
  - nights: int
  - roundTrip: boolean
  - days: List<ItineraryDay>              (Composition)
  - status: PlanStatus                    (DRAFT, DIKONFIRMASI, PERLU_TINJAU)

PlanChange
  - type: ChangeType                      (HARGA_NAIK, JADWAL_BERUBAH)
  - target: String                        (id transportasi/akomodasi)
  - newPrice: double / newDeparture: LocalDateTime
```

### 6.5 `service`
```
CostCalculator
  + calculateTotal(TripPlan): double      (BR-01 sampai BR-04)
  + calculateBreakdown(TripPlan): Map<String, Double>   (transportasi, akomodasi, aktivitas)

AlternativeFinder                          (Dependency ke CostCalculator)
  + findAlternatives(TripPlan, List<Transportation>, List<Accommodation>): List<TripPlan>
      urut biaya terendah (PriorityQueue atau sort dengan Comparator)
      throws NoAlternativeFoundException

TravelPlanner
  - catalog: Map<String, Destination>     (HashMap)
  - plans: List<TripPlan>                  (ArrayList)
  - calculator: CostCalculator
  - finder: AlternativeFinder
  + createPlan(...): TripPlan             throws InvalidPlanException
  + suggestActivities(TripPlan): List<Activity>      (sesuai preferensi, BR-06)
  + confirmPlan(TripPlan): void           throws BudgetExceededException
  + applyChange(TripPlan, PlanChange): List<TripPlan>
        update harga/jadwal → status PERLU_TINJAU → cari alternatif
```

### 6.6 `repository`
```
PlanRepository
  + savePlans(List<TripPlan>), loadPlans(): List<TripPlan>
  + loadCatalog(): data destinasi, transportasi, akomodasi
  Format: JSON di data/. Jika file tidak ada, muat data/seed.json.
  (Catatan Gson: kelas abstract perlu adapter/field `type` untuk deserialisasi.)
```

### 6.7 `exception`
- `BudgetExceededException extends Exception` – total biaya melebihi anggaran (BR-05)
- `NoAlternativeFoundException extends Exception` – tidak ada alternatif (BR-08)
- `InvalidPlanException extends Exception` – input tidak valid (BR-09)

## 7. Relasi Ringkas
| Relasi | Antar kelas |
|---|---|
| Inheritance | `Flight`, `Train`, `Bus` → `Transportation`; `Hotel`, `Hostel` → `Accommodation` |
| Realization | `Transportation` dan `Accommodation` → `Priceable` |
| Association | `TripPlan` → `Traveler`, `Destination`, `Transportation`, `Accommodation` |
| Aggregation | `Destination` o— `Activity`; `ItineraryDay` o— `Activity` |
| Composition | `TripPlan` ◆— `ItineraryDay`; `TripPlan` ◆— `Budget` |
| Dependency | `TravelPlanner` ..> `CostCalculator`, `AlternativeFinder` |

## 8. Mapping Konsep PBO (wajib ada di kode)
| Konsep | Bukti di kode |
|---|---|
| Class, Object, Constructor | Semua kelas model, validasi di constructor |
| Encapsulation | Atribut private + getter/setter; `Budget.spend()` menjaga `spent` |
| Inheritance | Subclass transportasi dan akomodasi |
| Polymorphism | Override `calculateCost()`; `List<Transportation>` diproses seragam |
| Abstraction | `Transportation`, `Accommodation`, `Priceable` |
| Assoc/Aggr/Comp | Lihat bagian 7 |
| Exception Handling | Tiga custom exception + try/catch di UI |
| Collection | `ArrayList`, `HashMap`, `HashSet`, `PriorityQueue`/`TreeSet` |

## 9. Alur Utama
1. **Buat rencana:** input traveler, destinasi, jumlah orang, malam, anggaran → validasi (BR-09) → pilih transportasi dan akomodasi → `TripPlan` berstatus `DRAFT`.
2. **Susun itinerari:** sistem menyarankan aktivitas sesuai preferensi → traveler memilih → masuk `ItineraryDay` (maks. 3 per hari).
3. **Hitung dan konfirmasi:** `CostCalculator` menghitung total → bandingkan dengan anggaran → `DIKONFIRMASI` atau `BudgetExceededException`.
4. **Perubahan:** `PlanChange` diterapkan → status `PERLU_TINJAU` → `AlternativeFinder` menawarkan rencana pengganti termurah dalam anggaran → traveler memilih salah satu.

## 10. Antarmuka (4 layar)
1. **Buat rencana:** form destinasi, jumlah orang, malam, anggaran, pilihan transportasi/akomodasi.
2. **Itinerari:** daftar hari dan aktivitas, tombol tambah/hapus aktivitas.
3. **Ringkasan biaya:** rincian biaya, sisa anggaran, tombol konfirmasi.
4. **Perubahan dan alternatif:** tombol simulasi perubahan harga/jadwal, daftar alternatif berurutan.

## 11. Data Awal (`data/seed.json`)
- 4 destinasi, masing-masing minimal 4 aktivitas dengan kategori berbeda.
- Minimal 6 transportasi (campuran pesawat, kereta, bus) dan 5 akomodasi (hotel dan hostel).
- 1 traveler contoh dan 1 rencana contoh agar demo langsung terlihat hidup.

## 12. Skenario Uji Minimal (10)
1. Biaya pesawat dihitung benar (termasuk bagasi)
2. Biaya hotel benar untuk jumlah kamar dari `ceil(orang/2)`
3. Biaya hostel dihitung per orang per malam
4. Total biaya = transportasi + akomodasi + aktivitas
5. Pulang-pergi menggandakan biaya transportasi
6. Rencana dalam anggaran berhasil dikonfirmasi
7. Rencana melebihi anggaran → `BudgetExceededException`
8. Malam ≤ 0 atau anggaran ≤ 0 → `InvalidPlanException`
9. Harga tiket naik → status `PERLU_TINJAU` dan alternatif terurut dari termurah
10. Tidak ada alternatif dalam anggaran → `NoAlternativeFoundException`

## 13. Struktur Folder
```
src/main/java/travelplanner/{Main.java, model/, contract/, service/, repository/, exception/, ui/}
src/test/java/travelplanner/
data/   docs/   screenshots/
```
Pada `pom.xml`, ubah `main.class` menjadi `travelplanner.Main` dan `groupId` bila perlu.

## 14. Aturan Kerja untuk AI
- Kerjakan **satu modul per prompt**; jangan mengubah file di luar yang diminta.
- Kode harus compile dan dapat dijalankan; jelaskan cara menjalankannya.
- Jangan membuat hasil pengujian palsu; tampilkan hanya hasil yang benar-benar dijalankan.
- Jika spesifikasi ambigu, ajukan satu pertanyaan sebelum menulis kode.
- Setelah menulis kode, ringkas dalam 3–5 poin apa yang dibuat dan konsep PBO mana yang diterapkan.

## 15. Definisi Selesai
- [ ] Aplikasi berjalan dari `Main.java`
- [ ] 4 layar/menu berfungsi
- [ ] Semua konsep di bagian 8 terpenuhi
- [ ] 10 skenario uji dijalankan dan dicatat
- [ ] Data tersimpan dan terbaca ulang
- [ ] README dan tautan repo sudah ada di laporan