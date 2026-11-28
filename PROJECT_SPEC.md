# PROJECT_SPEC – Smart City Resource Management Simulator (D25)

> Tempel file ini di awal setiap sesi AI coding. Jika ada konflik antara permintaan prompt dan file ini, ikuti file ini lalu beri tahu saya.

## 1. Ringkasan
Simulator pengelolaan fasilitas kota pintar: penerangan jalan, transportasi, sampah, dan distribusi air. Sistem mencatat laporan gangguan, menghitung prioritas pemeliharaan, menugaskan teknisi, memantau penggunaan sumber daya, dan menjalankan simulasi per siklus waktu.

Mata kuliah: Pemrograman Berorientasi Objek (UAS 2026/2027). Fokus penilaian: OOA, OOD, OOP, bukan tampilan.

## 2. Teknologi dan Konvensi
- Bahasa: Java 17, build tool Maven.
- UI: JavaFX 
- Penyimpanan: file JSON (`data/`), library Gson.
- Pengujian: JUnit 5.
- Root package: `smartcity`
- Penamaan: kelas `PascalCase`, method/atribut `camelCase`, konstanta `UPPER_SNAKE_CASE`.
- Semua atribut `private`; akses lewat getter/setter. Hindari field `public`.
- Komentar singkat (Bahasa Indonesia) pada bagian yang menerapkan konsep PBO.
- Jangan menambah library di luar daftar tanpa konfirmasi.

## 3. Aktor
| Aktor | Peran |
|---|---|
| Admin Kota | Kelola fasilitas, tugaskan teknisi, jalankan simulasi, lihat laporan |
| Teknisi | Lihat tugas, update status perbaikan |
| Warga | Lapor gangguan |

## 4. Aturan Bisnis
- **BR-01** Skor prioritas = `criticalLevel * 10 + severity * 5 + lamaGangguanDalamJam`.
- **BR-02** Satu teknisi hanya memegang satu tugas aktif.
- **BR-03** Laporan dengan skor tertinggi diproses lebih dulu (`PriorityQueue`).
- **BR-04** Laporan wajib punya fasilitas valid dan deskripsi tidak kosong; severity 1–5.
- **BR-05** Penggunaan sumber daya melewati ambang memicu peringatan (`isOverThreshold()`).
- **BR-06** Tugas hanya dapat diselesaikan oleh teknisi yang ditugaskan.
- **BR-07** Saat laporan masuk, status fasilitas menjadi `RUSAK`; saat tugas selesai kembali `NORMAL`.
- **BR-08** Pada setiap siklus simulasi, skor prioritas laporan yang masih menunggu dihitung ulang.

## 5. Kebutuhan
**Fungsional**
- FR-01 Kelola data fasilitas (tambah, ubah, hapus, lihat)
- FR-02 Lapor gangguan
- FR-03 Hitung prioritas otomatis
- FR-04 Tugaskan teknisi
- FR-05 Update status perbaikan
- FR-06 Pantau penggunaan sumber daya
- FR-07 Jalankan simulasi per siklus
- FR-08 Lihat laporan dan riwayat

**Nonfungsional**
- NFR-01 Kinerja: satu siklus simulasi selesai < 2 detik untuk 100 fasilitas
- NFR-02 Usability: antarmuka dapat dipakai tanpa pelatihan
- NFR-03 Keandalan: data tersimpan saat aplikasi ditutup dan tidak rusak jika input tidak valid

## 6. Desain Kelas
Package: `model`, `contract`, `service`, `repository`, `exception`, `ui`.

### 6.1 `contract`
```
<<interface>> Maintainable
  + repair(): void
  + needsMaintenance(): boolean

<<interface>> Monitorable
  + getUsage(): double
  + isOverThreshold(): boolean
```

### 6.2 `model` – fasilitas (Inheritance, Polymorphism, Abstraction)
```
<<abstract>> CityFacility implements Maintainable
  - id: String               (final)
  - name: String
  - location: String
  - criticalLevel: int       (1–5)
  - status: FacilityStatus   (NORMAL, RUSAK, DALAM_PERBAIKAN)
  + CityFacility(id, name, location, criticalLevel)
  + calculateMaintenanceCost(): double      <<abstract>>
  + getStatusInfo(): String                 (boleh di-override)
  + repair(), needsMaintenance()
  + getter/setter

StreetLight extends CityFacility, implements Monitorable
  - wattage: int
  - energyKwh: double
  biaya = 75_000 + wattage * 500

TransportUnit extends CityFacility
  - routeCode: String
  - passengerLoad: int
  biaya = 150_000 + passengerLoad * 1_000

WasteBin extends CityFacility, implements Monitorable
  - capacity: double
  - currentLoad: double
  biaya = 50_000 + currentLoad * 100
  isOverThreshold(): currentLoad >= 90% capacity

WaterPipeline extends CityFacility, implements Monitorable
  - flowRate: double
  - pressure: double
  biaya = 200_000 + flowRate * 2_000
```

### 6.3 `model` – lainnya
```
FaultReport
  - id: String
  - facility: CityFacility               (Association)
  - description: String
  - severity: int                         (1–5)
  - reportedAt: LocalDateTime
  - priorityScore: int
  + getter/setter

Technician
  - id: String
  - name: String
  - available: boolean
  - activeTask: MaintenanceTask           (Aggregation, boleh null)
  + takeTask(MaintenanceTask), finishTask()

MaintenanceTask
  - id: String
  - report: FaultReport
  - technician: Technician
  - status: TaskStatus                    (MENUNGGU, DIKERJAKAN, SELESAI)
  - startedAt, finishedAt: LocalDateTime
  + assign(), complete()

ResourceUsage
  - facilityId: String
  - type: String                          (LISTRIK, AIR, SAMPAH)
  - amount: double
  - timestamp: LocalDateTime
```

### 6.4 `service`
```
PriorityCalculator
  + calculate(FaultReport): int           (sesuai BR-01)

CitySimulator                             (Composition: memiliki daftar fasilitas)
  - facilities: List<CityFacility>        (ArrayList)
  - technicians: List<Technician>
  - queue: PriorityQueue<FaultReport>     (skor tertinggi dulu)
  - tasks: Map<String, MaintenanceTask>   (HashMap)
  - alerts: List<String>
  - calculator: PriorityCalculator        (Dependency)
  + addReport(FaultReport): void          throws InvalidReportException
  + assignNext(): MaintenanceTask         throws NoTechnicianAvailableException
  + completeTask(taskId, technicianId): void
  + runCycle(): List<String>              (cek ambang, hitung ulang prioritas, kembalikan peringatan)
```

### 6.5 `repository`
```
FacilityRepository
  + saveAll(List<CityFacility>), findAll(): List<CityFacility>
  + saveReports(...), loadReports(...)
  Format: JSON di folder data/. Jika file tidak ada, muat data/seed.json.
```

### 6.6 `exception`
- `InvalidReportException extends Exception` – laporan tidak valid (BR-04)
- `NoTechnicianAvailableException extends Exception` – semua teknisi sibuk (BR-02)
- (opsional) `FacilityNotFoundException extends Exception`

## 7. Relasi Ringkas
| Relasi | Antar kelas |
|---|---|
| Inheritance | 4 subclass → `CityFacility` |
| Realization | `CityFacility` → `Maintainable`; fasilitas tertentu → `Monitorable` |
| Association | `FaultReport` → `CityFacility`; `MaintenanceTask` → `FaultReport` |
| Aggregation | `Technician` o— `MaintenanceTask` |
| Composition | `CitySimulator` ◆— `CityFacility` |
| Dependency | `CitySimulator` ..> `PriorityCalculator` |

## 8. Mapping Konsep PBO (wajib ada di kode)
| Konsep | Bukti di kode |
|---|---|
| Class, Object, Constructor | Semua kelas model, validasi di constructor |
| Encapsulation | Atribut private + getter/setter |
| Inheritance | Subclass fasilitas |
| Polymorphism | Override `calculateMaintenanceCost()`/`getStatusInfo()`; `List<CityFacility>` diproses seragam |
| Abstraction | `CityFacility`, `Maintainable`, `Monitorable` |
| Assoc/Aggr/Comp | Lihat bagian 7 |
| Exception Handling | Dua custom exception + try/catch di UI |
| Collection | `ArrayList`, `HashMap`, `PriorityQueue` |

## 9. Alur Utama
1. **Lapor gangguan:** validasi → hitung skor → status fasilitas `RUSAK` → masuk antrean → simpan.
2. **Penugasan:** ambil laporan skor tertinggi → cari teknisi `available` → buat `MaintenanceTask` → teknisi sibuk → status fasilitas `DALAM_PERBAIKAN`.
3. **Selesai tugas:** validasi teknisi (BR-06) → task `SELESAI` → teknisi tersedia → fasilitas `NORMAL`.
4. **Siklus simulasi:** perbarui penggunaan sumber daya → cek ambang → buat peringatan → hitung ulang prioritas → simpan.

## 10. Antarmuka (4 layar)
1. **Dashboard:** jumlah fasilitas per status, jumlah laporan menunggu, daftar peringatan.
2. **Form lapor gangguan:** pilih fasilitas, deskripsi, severity.
3. **Tugas dan penugasan:** antrean prioritas, daftar teknisi, tombol tugaskan dan selesaikan.
4. **Riwayat dan laporan:** daftar laporan beserta status dan waktu.

## 11. Data Awal (`data/seed.json`)
- Minimal 10 fasilitas (campuran 4 jenis, criticalLevel bervariasi 1–5).
- 3 teknisi (semua `available = true`).
- 2–3 laporan contoh agar demo langsung terlihat hidup.

## 12. Skenario Uji Minimal (10)
1. Laporan valid masuk antrean
2. Deskripsi kosong ditolak
3. Severity di luar 1–5 ditolak
4. Skor prioritas dihitung benar (sesuai BR-01)
5. Dua laporan berbeda skor: skor tertinggi keluar lebih dulu
6. Penugasan berhasil saat teknisi tersedia
7. Penugasan gagal saat semua teknisi sibuk (exception)
8. Teknisi lain tidak boleh menyelesaikan tugas (BR-06)
9. Penyelesaian tugas mengembalikan status fasilitas ke `NORMAL`
10. `WasteBin` ≥ 90% kapasitas memicu peringatan saat `runCycle()`

## 13. Struktur Folder
```
src/main/java/smartcity/{Main.java, model/, contract/, service/, repository/, exception/, ui/}
src/test/java/smartcity/
data/   docs/   screenshots/
```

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
