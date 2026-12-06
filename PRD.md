# PRD.md
# Product Requirements Document
## Sistem Informasi Graf & Alokasi Posko (SIGAP)

- **Nama aplikasi:** Sistem Informasi Graf & Alokasi Posko
- **Singkatan:** SIGAP
- **Status:** Baseline requirement
- **Jenis:** Aplikasi akademik Java CLI
- **Bahasa:** Java 25
- **Build:** Maven
- **Penyimpanan:** In-memory; data reset saat aplikasi dimulai ulang
- **Workflow pengembangan:** AI menghasilkan file sesuai path; tim menyusun file ke direktori lokal dan menguji melalui Visual Studio Code.

---

## 1. Product overview

SIGAP adalah aplikasi CLI untuk mensimulasikan pendataan posko bencana, antrean permintaan bantuan logistik, pemantauan stok, prioritas pengungsi, pencarian posko, dan analisis konektivitas jalur distribusi.

Fokus proyek adalah implementasi dan demonstrasi struktur data serta algoritma sesuai RPS. Data posko, jumlah pengungsi, stok, dan jarak graph adalah data simulasi, bukan data operasional lapangan.

## 2. Goals

1. Mengintegrasikan materi TDA dan struktur data dalam satu program.
2. Memastikan empat modul memakai satu kontrak data.
3. Mengimplementasikan Queue dan Stack manual dari scratch.
4. Mengimplementasikan Set, Quick Sort, Shell Sort, Binary Search, Linear Search, BST, Hash Table, BFS, DFS, dan Prim.
5. Menyediakan CLI yang mudah dipahami dan tahan terhadap input tidak valid.
6. Memungkinkan AI menghasilkan file secara bertahap, kemudian file ditata dan diuji pada direktori lokal VS Code.
7. Menjaga program cukup sederhana untuk diselesaikan dalam waktu pengerjaan sekitar dua minggu dan mudah dijelaskan saat presentasi.

## 3. Non-goals

- Tidak menggunakan database eksternal.
- Tidak memakai API peta, GPS, atau routing real-time.
- Tidak membangun GUI/web app atau autentikasi.
- Tidak mengklaim data simulasi sebagai informasi bencana aktual.
- Tidak mengklaim BFS sebagai rute km terpendek atau MST sebagai urutan perjalanan kendaraan.
- Tidak menggunakan library Java untuk menggantikan implementasi Queue, Stack, BST, Hash Table, dan algoritma wajib.

## 4. Technology decisions

| Area | Decision |
|---|---|
| Language | Java 25 |
| Build | Maven |
| IDE / local verification | Visual Studio Code |
| Interface | Console / CLI |
| Main data store | `ArrayList<Posko>` |
| Queue | Manual circular array |
| Stack | Manual array |
| Set | `LinkedHashSet<String>` |
| BST | Custom implementation |
| Hash Table | Custom array + Linear Probing |
| Graph | `double[6][6]` adjacency matrix |
| Seed source | `DataSeeder.java` |
| Tests | JUnit 5 |
| Persistence | None |

### 4.1 AI-generated files and local workflow

AI assistant menghasilkan source files dengan path relatif sesuai struktur di dokumen ini. File hasil generasi bukan otomatis bagian dari local workspace.

Workflow:
1. Minta AI membuat satu tahap/file set yang dependency-nya sudah tersedia.
2. AI menyertakan path lengkap, isi file, dan dependency yang dibutuhkan.
3. Unduh atau salin file ke direktori lokal sesuai path.
4. Buka root project melalui VS Code.
5. Jalankan `mvn test` dan `mvn package`.
6. Perbaiki error berdasarkan output aktual, bukan asumsi.
7. Update `PLAN.md` setelah hasil verifikasi diketahui.

Jangan mengklaim program sudah berjalan sebelum benar-benar diuji di local environment.

---

## 5. Shared data contract

Semua modul wajib menggunakan class `Posko` yang sama. Untuk konsistensi Java, semua atribut menggunakan camelCase. Kontrak snake_case pada rancangan awal diganti oleh kontrak final berikut.

### 5.1 Posko

| Attribute | Java type | Description / validation |
|---|---|---|
| `kodePosko` | `String` | Unique; format `PSK-WIL-NNN`; exactly 11 characters |
| `namaLokasi` | `String` | Nama lokasi; tidak boleh kosong |
| `kecamatan` | `String` | Salah satu dari lima kecamatan yang diizinkan |
| `jumlahPengungsi` | `int` | Jumlah jiwa; `>= 0` |
| `stokLogistik` | `double` | Sisa logistik dalam kg; finite dan `>= 0` |
| `status` | `String` | Salah satu dari tiga status yang diizinkan |

Allowed kecamatan:
- `Pangalengan`
- `Ciwidey`
- `Majalaya`
- `Rancaekek`
- `Lembang`

Allowed status:
- `Menunggu Bantuan`
- `Dalam Penyaluran`
- `Terkendali`

Java fields tetap `private`. Getter/setter mengikuti camelCase Java, misalnya `getKodePosko()` dan `setStokLogistik(double stokLogistik)`.

### 5.2 PermintaanBantuan

Pisahkan data permintaan dari data master posko.

| Attribute | Java type | Rule |
|---|---|---|
| `requestId` | `long` | ID unik selama program berjalan |
| `kodePosko` | `String` | Harus merujuk ke posko yang ada |
| `jumlahBantuanKg` | `double` | finite dan `> 0` |
| `createdAt` | `LocalDateTime` | Waktu permintaan diterima |

Permintaan menyimpan kode posko, bukan salinan mutable dari objek `Posko`.

### 5.3 Naming contract

- Java class: `PascalCase`, contoh `PermintaanBantuan`.
- Field, variable, method: `camelCase`, contoh `jumlahPengungsi`.
- Constant: `UPPER_SNAKE_CASE`, contoh `BATAS_RASIO_LOGISTIK`.
- Package: lowercase.
- Jangan mencampur `kode_posko` dengan `kodePosko` dalam source code. Kontrak final Java adalah camelCase.

---

## 6. Storage / database schema

SIGAP tidak menggunakan database SQL. Bagian ini mendefinisikan skema penyimpanan in-memory.

| Storage | Data | Responsibility |
|---|---|---|
| `PoskoRepository` | `ArrayList<Posko>` | Satu-satunya master data posko |
| `ManualQueue<PermintaanBantuan>` | Pending requests | Antrean FIFO |
| `ManualStack<PermintaanBantuan>` | Pending input history | Undo LIFO |
| `Set<String>` | Kecamatan | Data wilayah unik |
| `PoskoBST` | Posko indexed by `(stokLogistik, kodePosko)` | Stok paling minimum |
| `PoskoHashTable` | Posko indexed by `kodePosko` | Lookup profil cepat |
| `PoskoGraph` | `double[6][6]` | Konektivitas dan jarak antar titik |

The repository is the source of truth. BST and Hash Table are derived indexes and must be refreshed after relevant updates.

---

## 7. Startup data and DataSeeder

### 7.1 Posko seed data

Saat program dimulai:
- Muat 12–15 data dummy posko.
- Semua kode unik dan valid dengan format `PSK-WIL-NNN`.
- Seluruh lima kecamatan terwakili.
- Variasikan jumlah pengungsi dan stok, termasuk posko dengan stok rendah.
- Data seed deterministik; jangan acak pada startup.
- Bangun Set, BST, dan Hash Table dari data master.

### 7.2 Centralized graph matrix

`DataSeeder.java` menjadi satu-satunya sumber data untuk enam vertex dan matriks adjacency `6×6`.

Vertex:

| Index | Name |
|---:|---|
| 0 | Posko Utama Bandung |
| 1 | Pangalengan |
| 2 | Ciwidey |
| 3 | Majalaya |
| 4 | Rancaekek |
| 5 | Lembang |

Graph matrix:
- Tipe: `double[6][6]`.
- `0.0` pada diagonal.
- Nilai positif berarti jalur langsung tersedia; nilai menyatakan estimasi jarak km.
- Nilai `0.0` pada pasangan non-diagonal berarti tidak ada koneksi langsung / jalur disimulasikan terputus akibat longsor atau banjir.
- Untuk graph undirected, matriks wajib simetris.
- Matriks disepakati bersama dan tidak boleh didefinisikan ulang di Modul 4.
- Semua jarak adalah estimasi simulasi, bukan rute atau jarak jalan terverifikasi.

`DataSeeder` menyediakan data seed Posko dan graph agar seluruh anggota menggunakan dataset yang identik.

---

## 8. Folder structure

```text
sigap/
├── CLAUDE.md
├── PRD.md
├── PLAN.md
├── README.md
├── pom.xml
├── .gitignore
│
└── src/
    ├── main/
    │   └── java/
    │       └── id/ac/sigap/
    │           ├── app/
    │           │   ├── Main.java
    │           │   └── MenuController.java
    │           ├── model/
    │           │   ├── Posko.java
    │           │   └── PermintaanBantuan.java
    │           ├── data/
    │           │   ├── DataSeeder.java
    │           │   └── PoskoRepository.java
    │           ├── structures/
    │           │   ├── ManualQueue.java
    │           │   └── ManualStack.java
    │           ├── module1/
    │           │   ├── KodePoskoValidator.java
    │           │   ├── AntreanService.java
    │           │   └── KecamatanRegistry.java
    │           ├── module2/
    │           │   ├── SortSearchService.java
    │           │   └── BenchmarkService.java
    │           ├── module3/
    │           │   ├── PoskoBST.java
    │           │   ├── PoskoHashTable.java
    │           │   └── IndexService.java
    │           ├── module4/
    │           │   └── PoskoGraph.java
    │           └── util/
    │               ├── ConsoleInput.java
    │               └── DisplayFormatter.java
    │
    └── test/
        └── java/
            └── id/ac/sigap/
                ├── data/
                ├── structures/
                ├── module1/
                ├── module2/
                ├── module3/
                └── module4/
```

Folder responsibilities:
- `app`: entry point and menu orchestration.
- `model`: shared domain classes.
- `data`: deterministic seed and authoritative repository.
- `structures`: manual Queue and Stack implementations.
- `module1`–`module4`: coursework algorithms.
- `util`: reusable CLI parsing/formatting.
- `src/test`: JUnit tests.

No module may define its own `Posko` or `main` method.

---

## 9. Functional requirements

### FR-01 — Startup

1. `Main` creates `DataSeeder` / loads seed data.
2. Initialize repository with 12–15 Posko records.
3. Initialize six graph vertices and matrix from `DataSeeder`.
4. Initialize manual Queue and Stack.
5. Build Set, BST, and Hash Table.
6. Display startup summary and main menu.

Acceptance:
- Startup succeeds.
- Seed codes are valid and unique.
- All five kecamatan are present.
- Graph matrix dimensions are 6×6 and symmetric.

### FR-02 — Character-by-character code validation

Method: `validasiKodePosko(String kodePosko)`.

Rules:
- Length exactly 11.
- Index `0..2`: `P`, `S`, `K`.
- Index `3`: `-`.
- Index `4..6`: uppercase `A..Z`.
- Index `7`: `-`.
- Index `8..10`: digits `0..9`.
- Code must also exist in repository before accepting a request.

Invalid input must not mutate Queue, Stack, Set, repository, BST, or Hash Table.

### FR-03 — Register assistance request

Input:
- `kodePosko`
- `jumlahBantuanKg`

Validation:
- Format valid and code exists.
- Quantity finite and greater than zero.
- Queue and Stack have capacity.

On success:
1. Create request with unique ID and timestamp.
2. `enqueue(request)` to manual Queue.
3. `push(request)` to manual Stack.
4. Register the posko kecamatan in the unique Set.
5. Show confirmation and pending queue size.

If either structure is full, reject safely without leaving Queue and Stack inconsistent. Check both capacities before mutating, or roll back the first operation if the second fails.

### FR-04 — Manual Queue

Implement a fixed-capacity circular array, e.g. capacity 100.

Required primitive operations:
- `enqueue(T item)`
- `dequeue()`
- `peek()`
- `isEmpty()`
- `isFull()`
- `size()`

Expected behavior:
- FIFO.
- Circular wrap-around.
- Full queue rejects new item cleanly.
- Empty dequeue/peek returns a documented safe result or throws a controlled custom exception.
- No use of Java's built-in Queue / Deque.

### FR-05 — Manual Stack

Implement a fixed-capacity array, e.g. capacity 100.

Required primitive operations:
- `push(T item)`
- `pop()`
- `peek()`
- `isEmpty()`
- `isFull()`
- `size()`

Expected behavior:
- LIFO.
- `top` starts at `-1`.
- Full push and empty pop/peek handled safely.
- No use of `java.util.Stack` or `Deque`.

### FR-06 — Process Queue and update stock

Processing one request:
1. Check Queue not empty.
2. `dequeue()` the oldest request.
3. Find canonical Posko by `kodePosko`.
4. Set transient status to `Dalam Penyaluran` while applying the simulated delivery.
5. Add `jumlahBantuanKg` to `stokLogistik`.
6. Recalculate final status:
   - If `stokLogistik >= jumlahPengungsi * 0.5`, set `Terkendali`.
   - Otherwise set `Menunggu Bantuan`.
7. Remove the processed request ID from the undo Stack while preserving remaining stack order.
8. Refresh BST and upsert Hash Table.
9. Display updated stock and status.

The process operation represents approval immediately followed by delivery of the requested quantity. There is no separate delivery-confirmation menu.

The status `Dalam Penyaluran` is a transient internal transition during this synchronous operation; after completion, the persisted final status follows the ratio rule above.

### FR-07 — Undo last pending input

- Undo the newest request still pending.
- Pop the latest request from Stack.
- Remove the matching request ID from Queue while preserving FIFO order.
- If Queue removal is implemented by rebuilding, dequeue all items to a temporary buffer and enqueue all except the target.
- If no pending request, show a friendly message.
- A processed request is not undoable.

**Stack synchronization after FIFO processing:** Queue removes the oldest item, but Stack's top is the newest. To remove the processed request from the bottom of the pending history, use a temporary stack/array:
1. Pop all current stack entries into temporary storage.
2. Omit the matching `requestId`.
3. Push retained entries back in reverse-pop order so the original LIFO ordering is restored.
4. Test that Queue and Stack contain the same pending IDs after multiple enqueue/process/undo sequences.

All movement must use the manual Stack's primitive operations; temporary storage is only an implementation aid.

### FR-08 — Recursive refugee total

Method: `hitungTotalPengungsiRekursif(List<Posko> list, int index)`.

- Base case: `index >= list.size()` returns `0`.
- Recursive case: `list.get(index).getJumlahPengungsi() + recursiveCall(index + 1)`.
- Empty list returns `0`.
- Do not replace recursion with a loop in this method.

### FR-09 — Unique kecamatan Set

- Use `Set<String>` / `LinkedHashSet<String>`.
- Add kecamatan from the seed Posko and accepted reports according to the agreed application interpretation.
- Display each value once.
- Set prevents duplicates.

### FR-10 — Sorting and searching

**Quick Sort**
- Sort by `jumlahPengungsi` descending.
- Tie-break by `kodePosko` ascending.
- Implement manually; use a copy for display.

**Shell Sort**
- Sort by `stokLogistik` ascending.
- Tie-break by `kodePosko` ascending.
- Implement manually; use a copy for display.

**Binary Search**
- Sort a copy by `kodePosko` ascending.
- Search exact code.
- Return matching record or not found.

**Linear Search**
- Case-insensitive substring search on `namaLokasi`.
- Return all matches.

### FR-11 — BST stock index

- Custom BST with composite key `(stokLogistik, kodePosko)`.
- Smaller stock goes left; larger goes right; same stock uses code as tie-break.
- In-order traversal shows stock ascending.
- Leftmost node is the posko with minimum stock.
- Minimum-stock lookup must not scan the whole repository.
- After stock changes, rebuild BST from repository or correctly remove/reinsert the changed key. Rebuilding is acceptable for this small dataset.
- Function name should be clear, e.g. `cariPoskoStokMinimum()`.

### FR-12 — Hash Table

- Fixed prime capacity `SIZE = 23`.
- Hash index = sum of character/ASCII values of `kodePosko` modulo 23.
- Collision resolution: Linear Probing `(index + 1) % SIZE`.
- Lookup by exact code.
- Upsert existing key rather than duplicate.
- Handle full table safely; never loop forever.
- Hash table stores/references canonical Posko records or refreshes values after updates.

### FR-13 — Graph BFS, DFS, and Prim

Graph data comes only from `DataSeeder.java`.

**BFS**
- Use a manual Queue if appropriate for the RPS demonstration; if using the same generic `ManualQueue`, capacity must support six vertices.
- Input origin and destination.
- Use visited and predecessor arrays.
- Return path with the fewest edges/hops.
- A `0` non-diagonal matrix value means no edge.
- Do not describe result as minimum kilometer route.

**DFS**
- Recursive traversal using `visited[6]`.
- Show traversal order and unreachable vertices from the selected origin.
- Optionally enumerate connected components.

**Prim MST**
- Start from vertex 0 by default.
- Select the smallest positive edge from visited to unvisited.
- Print selected edges and total km.
- For a connected six-vertex graph, exactly five edges are selected.
- If graph is disconnected, report that no complete MST exists.
- Label result as minimum spanning network, not vehicle itinerary.

### FR-14 — Benchmark

- Generate 500 simulated Posko records with unique codes.
- Use fixed random seed for reproducibility.
- Give Quick Sort and Shell Sort equivalent copies of the same generated dataset.
- Measure with `System.nanoTime()`.
- Exclude data generation and copying from timed region.
- Warm up and repeat measurements where practical; report average ms.
- State that result is environment-dependent and illustrative.

---

## 10. CLI menu

```text
=== SISTEM INFORMASI GRAF & ALOKASI POSKO (SIGAP) ===
1. Input Permintaan Bantuan
2. Proses Antrean Bantuan / Undo Input Terakhir
3. Urutkan Prioritas Pengungsi & Cari Data Posko
4. Cek Posko Stok Kritis (BST) & Lacak Instan (Hash)
5. Cek Akses Jalur & Jaringan Distribusi (Graph)
6. Uji Performa Algoritma (Benchmark 500 Data)
0. Keluar
Pilih menu:
```

Suggested submenus:

**Menu 2**
- Proses antrean terdepan
- Undo input terakhir
- Lihat antrean pending
- Kembali

**Menu 3**
- Quick Sort prioritas pengungsi
- Shell Sort stok logistik
- Binary Search kode posko
- Linear Search nama lokasi
- Hitung total pengungsi (rekursif)
- Tampilkan kecamatan unik
- Kembali

**Menu 4**
- Tampilkan BST in-order
- Tampilkan posko stok minimum
- Cari posko via Hash Table
- Kembali

**Menu 5**
- BFS: jalur dengan hop minimum
- DFS: cek konektivitas
- Prim: hitung MST
- Tampilkan matriks adjacency
- Kembali

---

## 11. Module ownership and contracts

> Daftar method di bawah adalah usulan awal. **Signature final dan mengikat ada di `PLAN.md` Section 10** (misalnya `validasiKodePosko` ada di `KodePoskoValidator` dan bersifat static, `getWilayahUnik` ada di `KecamatanRegistry`, `hitungTotalPengungsiRekursif` static di `AntreanService`, dan indeks dikelola lewat `IndexService`). Jika berbeda, `PLAN.md` Section 10 yang berlaku.

### Anggota 1 — Module 1 + app

Responsibilities:
- `KodePoskoValidator`
- `ManualQueue` / `ManualStack` coordination
- `AntreanService`
- Undo and processing
- Recursive total
- Kecamatan Set
- `Main` and `MenuController`

Suggested methods:
- `boolean validasiKodePosko(String kodePosko)`
- `boolean tambahAntrean(PermintaanBantuan request)`
- `Optional<PermintaanBantuan> prosesAntrean()`
- `boolean undoInputTerakhir()`
- `int hitungTotalPengungsiRekursif(List<Posko> list, int index)`
- `Set<String> getWilayahUnik()`

### Anggota 2 — Module 2

- `quickSortByPengungsi(List<Posko> list, int low, int high)`
- `shellSortByStok(List<Posko> list)`
- `int binarySearchByKode(List<Posko> sortedList, String target)`
- `List<Posko> linearSearchByLokasi(List<Posko> list, String nama)`
- `BenchmarkResult jalankanBenchmark()`

### Anggota 3 — Module 3

- `insertBST(Posko posko)`
- `List<Posko> tampilInOrderBST()`
- `Optional<Posko> cariPoskoStokMinimum()`
- `insertHash(Posko posko)` (upsert)
- `Optional<Posko> lacakPoskoHash(String kodePosko)`
- Index refresh/rebuild operation

### Anggota 4 — Module 4

- `initMatriksPosko()` (reads matrix from `DataSeeder`; does not define another matrix)
- `Optional<List<Integer>> telusurJalurBFS(int asal, int tujuan)`
- `List<Integer> cekKoneksiDFS(int asal)`
- `MstResult hitungRuteKonvoiMST(int asal)`

Prefer returning data structures/results from algorithms and letting CLI handle printing.

---

## 12. State synchronization invariants

These invariants must always hold:

1. Every pending request ID in Queue exists exactly once in Stack.
2. Every pending request ID in Stack exists exactly once in Queue.
3. Processing removes the oldest request from both pending structures.
4. Undo removes the newest pending request from both pending structures.
5. A processed request cannot reappear in pending structures.
6. Repository contains one Posko per unique `kodePosko`.
7. BST and Hash Table represent the latest canonical Posko values.
8. BST ordering is by `(stokLogistik, kodePosko)`.
9. Hash lookup for every seeded Posko returns the correct Posko.
10. Graph matrix is loaded from the single centralized seed definition.

---

## 13. Validation and edge cases

| Case | Expected behavior |
|---|---|
| Invalid menu option | Show message and repeat menu |
| Malformed code | Reject before mutation |
| Valid code format but unknown code | Reject |
| Quantity <= 0 / NaN / infinite | Reject |
| Queue full | Reject request; do not push Stack |
| Stack full | Reject request; do not enqueue Queue |
| Empty Queue | Process reports no pending request |
| Empty Stack | Undo reports no pending request |
| Process after multiple enqueue | FIFO order |
| Undo after multiple enqueue | Latest pending request removed |
| Process then undo | Processed request is not undoable |
| Queue wrap-around | FIFO order remains correct |
| Stack overflow / underflow | Controlled behavior |
| Duplicate Posko code | Reject seed / insertion |
| Duplicate stock values in BST | Code tie-break keeps all nodes |
| Hash collision | Linear probe to next slot |
| Hash table full | Controlled error |
| Empty BST | No data message |
| BFS unreachable | No path message |
| Disconnected graph + Prim | No complete MST message |
| Empty list recursion | Return zero |
| Stock below ratio | `Menunggu Bantuan` |
| Stock meets ratio | `Terkendali` |

---

## 14. Non-functional requirements

- CLI language: Indonesian.
- Code is beginner-readable and presentation-friendly.
- No unhandled input exception should terminate the program.
- No external database or network dependency.
- All seed data deterministic.
- Algorithms required by RPS are implemented manually.
- Source code compiles on Java 25.
- Unit tests cover normal paths, boundaries, and cross-structure synchronization.
- AI-generated files must follow this exact folder and package structure.

## 15. Acceptance checklist

- [ ] Application banner shows SIGAP full name.
- [ ] 12–15 deterministic dummy Posko load.
- [ ] `Posko` uses the exact camelCase contract in this PRD.
- [ ] `DataSeeder.java` is the only graph matrix source.
- [ ] Manual Queue has enqueue/dequeue/peek/isEmpty/isFull/size.
- [ ] Manual Stack has push/pop/peek/isEmpty/isFull/size.
- [ ] No `ArrayDeque` or `java.util.Stack` used for required structures.
- [ ] Queue and Stack remain synchronized after enqueue, dequeue, and undo.
- [ ] Character-by-character code validation works.
- [ ] Processing adds requested kg to stock.
- [ ] Status uses the `0.5 kg × jumlahPengungsi` threshold.
- [ ] BST leftmost node returns minimum stock.
- [ ] Hash Table handles collisions and updates.
- [ ] Quick Sort, Shell Sort, Binary Search, Linear Search work.
- [ ] BFS, DFS, Prim work against centralized graph matrix.
- [ ] Benchmark uses equivalent 500-record datasets.
- [ ] `mvn test` and `mvn package` pass in local VS Code terminal.

## 16. Confirmed project decisions

The following decisions were confirmed by the project owner and are no longer open:

1. Queue and Stack must be implemented manually from scratch.
2. Processing a dequeued request immediately adds `jumlahBantuanKg` to posko stock.
3. Final status after processing is determined by `stokLogistik >= jumlahPengungsi * 0.5`.
4. Most critical posko is the minimum-stock node (leftmost BST node).
5. The graph's six vertices and 6×6 matrix are centralized in `DataSeeder.java`.

The graph's numeric matrix values have been agreed by the four members and are recorded in `DataSeeder.java` (the single source). Reference values for tests are in `PLAN.md` Section 8.
