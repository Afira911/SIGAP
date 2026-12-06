# SIGAP — Sistem Informasi Graf & Alokasi Posko

Aplikasi Java berbasis CLI untuk mensimulasikan pengelolaan posko bencana: permintaan bantuan logistik, pemantauan stok, prioritas pengungsi, pencarian posko, dan konektivitas jalur distribusi.

SIGAP adalah proyek akademik untuk mendemonstrasikan struktur data dan algoritma sesuai RPS. **Seluruh data (posko, pengungsi, stok, jarak graph) adalah data simulasi**, bukan data operasional kebencanaan.

## Teknologi

| Area | Pilihan |
|---|---|
| Bahasa | Java 25 |
| Build | Maven |
| Antarmuka | Console / CLI |
| Penyimpanan | In-memory (data kembali ke seed setiap aplikasi dijalankan ulang) |
| Test | JUnit 5 |

## Prasyarat

- JDK 25 (`java -version`)
- Maven 3.9+ (`mvn -v`)

## Menjalankan

Dari root proyek:

```powershell
mvn clean test
mvn package
java -cp target/classes id.ac.sigap.app.Main
```

Alternatif setelah `mvn package` (manifest `Main-Class` sudah diatur di `pom.xml`):

```powershell
java -jar target/sigap-0.1.0-SNAPSHOT.jar
```

`Main` adalah satu-satunya entry point (`id.ac.sigap.app.Main`).

## Menu

```text
1. Input Permintaan Bantuan
2. Proses Antrean Bantuan / Undo Input Terakhir
3. Urutkan Prioritas Pengungsi & Cari Data Posko
4. Cek Posko Stok Kritis (BST) & Lacak Instan (Hash)
5. Cek Akses Jalur & Jaringan Distribusi (Graph)
6. Uji Performa Algoritma (Benchmark 500 Data)
0. Keluar
```

## Struktur dan Algoritma per Modul

| Modul | Isi |
|---|---|
| `structures` | `ManualQueue` (circular array) dan `ManualStack` (array), tanpa `ArrayDeque`/`java.util.Stack` |
| `module1` | Validasi kode karakter demi karakter, alur antrean + undo, total pengungsi rekursif, Set kecamatan unik |
| `module2` | Quick Sort (pengungsi turun), Shell Sort (stok naik), Binary Search (kode), Linear Search (nama lokasi), benchmark |
| `module3` | BST kunci `(stokLogistik, kodePosko)`, Hash Table kapasitas 23 dengan Linear Probing |
| `module4` | BFS (hop minimum), DFS rekursif (konektivitas), Prim MST (jaringan rentang minimum) |

Aturan penting:

- `PoskoRepository` adalah satu-satunya sumber data posko; BST dan Hash Table adalah indeks turunan.
- Setelah request diproses: stok bertambah sebesar `jumlahBantuanKg`; status akhir `Terkendali` jika `stokLogistik >= jumlahPengungsi * 0.5`, selain itu `Menunggu Bantuan`.
- Queue (FIFO) dan Stack (LIFO) selalu berisi himpunan `requestId` pending yang sama.
- Matriks graph 6×6 dan label vertex hanya berasal dari `DataSeeder`.

## Data Seed (acuan verifikasi)

| Fakta | Nilai |
|---|---|
| Jumlah posko | 15 (3 per kecamatan); 7 `Menunggu Bantuan`, 8 `Terkendali` |
| Total pengungsi | 4560 |
| Stok minimum | 25.0 kg, hanya `PSK-CWD-012` |
| Stok kembar | 120.0 pada `PSK-MJL-003` dan `PSK-RCK-014` |
| BFS 1→3 / 2→5 | `[1,0,3]` / `[2,0,5]` |
| DFS dari 0 | menjangkau 6 vertex |
| Prim dari 0 | 5 sisi: 0-5 (16.5), 0-4 (17.0), 4-3 (14.5), 0-2 (37.0), 2-1 (29.0); total 114.0 km |

## Skenario Demonstrasi

1. Jalankan aplikasi; periksa banner dan ringkasan 15 posko.
2. Menu 5 → tampilkan matriks adjacency; pastikan 6×6 dan simetris.
3. Menu 1 → masukkan kode salah format (mis. `PSK-ABC`); harus ditolak tanpa mengubah antrean.
4. Menu 1 → kode valid yang ada dengan `25.5` kg; lalu satu permintaan valid kedua.
5. Menu 2 → lihat antrean pending (2 item), lalu Undo; hanya permintaan terbaru yang terhapus.
6. Menu 2 → proses antrean terdepan; stok bertambah sesuai kg dan status mengikuti ambang 0.5 kg/jiwa.
7. Menu 2 → lihat antrean pending; permintaan yang sudah diproses tidak muncul dan tidak bisa di-undo.
8. Menu 3 → Binary Search kode posko tadi; cocokkan dengan Menu 4 → Hash Table.
9. Menu 4 → BST in-order (stok naik) dan posko stok minimum.
10. Menu 3 → Quick Sort dan Shell Sort; periksa urutan dan tie-break kode.
11. Menu 3 → total pengungsi rekursif dibandingkan jumlah manual; lalu kecamatan unik (5 nilai).
12. Menu 5 → BFS 1→3 (`[1,0,3]`, hop minimum, bukan km), DFS dari 0, Prim dari 0 (5 sisi, 114.0 km).
13. Menu 6 → benchmark 500 data (hasil bergantung mesin).

## Konteks Benchmark

Hasil benchmark bersifat ilustratif dan bergantung pada lingkungan. Isi tabel ini dari output benchmark yang benar-benar dijalankan; jangan memakai angka perkiraan.

| Item | Nilai |
|---|---|
| Mesin / CPU | 12th Gen Intel Core i3-1215U (6 core, 8 thread), RAM 7.7 GB |
| OS | Windows |
| Versi JDK | Java(TM) SE 25.0.2 LTS (build 25.0.2+10-LTS-69), HotSpot 64-Bit Server VM |
| Jumlah data / pengulangan | 500 data / 20 pengulangan |
| Rata-rata Quick Sort (ms) | 0.160 |
| Rata-rata Shell Sort (ms) | 0.501 |

## Keterbatasan

- Data bersifat simulasi dan tidak persisten; semua perubahan hilang saat aplikasi ditutup.
- Jarak graph adalah estimasi simulasi, bukan jarak jalan terverifikasi; tidak ada peta, GPS, atau routing real-time.
- BFS mencari jalur dengan jumlah sisi paling sedikit, bukan jarak km terpendek.
- Prim menghasilkan jaringan rentang minimum, bukan urutan perjalanan kendaraan.
- Graph seed selalu terhubung; kasus graph terputus hanya diuji lewat konstruktor package-private di test.
- Kapasitas Queue dan Stack tetap 100 permintaan pending.
- Hash Table berkapasitas tetap 23 slot, sehingga penuh jika posko lebih dari 23.
- Tidak ada GUI, web, database, maupun autentikasi.
