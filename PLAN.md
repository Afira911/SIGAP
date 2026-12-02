# PLAN.md
# Development Plan & Session Handoff
## Sistem Informasi Graf & Alokasi Posko (SIGAP)

> Update dokumen ini pada akhir setiap sesi. Jangan menandai pekerjaan selesai tanpa file atau hasil test yang benar-benar diverifikasi.

- **Project:** Sistem Informasi Graf & Alokasi Posko (SIGAP)
- **Language:** Java 21
- **Build:** Maven
- **Local IDE:** Visual Studio Code
- **Current phase:** Documentation baseline / pre-scaffold
- **Last updated:** 2026-12-02
- **Version:** 0.1.0-SNAPSHOT

---

## 1. Source-of-truth documents

- `CLAUDE.md`: aturan AI coding, tech stack, conventions, batasan.
- `PRD.md`: requirement, kontrak data, struktur folder, algoritma, acceptance criteria.
- `PLAN.md`: roadmap, ownership, status, dan session handoff.

Jangan mengubah keputusan yang sudah dikunci secara diam-diam. Jika ada konflik, jelaskan konflik dan minta persetujuan sebelum mengubah kontrak.

## 2. Confirmed decisions

| Topic | Final decision |
|---|---|
| Application name | Sistem Informasi Graf & Alokasi Posko (SIGAP) |
| Language | Java 21 |
| Build | Maven |
| Local test environment | VS Code |
| Interface | CLI |
| Storage | In-memory |
| Posko model | `kodePosko`, `namaLokasi`, `kecamatan`, `jumlahPengungsi`, `stokLogistik`, `status` |
| Request model | Separate `PermintaanBantuan` |
| Queue | Manual circular array, from scratch |
| Stack | Manual array, from scratch |
| Queue/Stack API | enqueue/dequeue/peek/isEmpty/isFull/size; push/pop/peek/isEmpty/isFull/size |
| Main collection | `ArrayList<Posko>` |
| Unique kecamatan | `LinkedHashSet<String>` |
| BST | Custom BST, composite key `(stokLogistik, kodePosko)` |
| Critical stock | Minimum `stokLogistik`, leftmost BST node |
| Hash | Custom array, capacity 23, Linear Probing |
| Graph | Undirected weighted `double[6][6]` matrix |
| Graph seed | Centralized in `DataSeeder.java` |
| Stock update | On dequeue/process, add request quantity to stock |
| Final status | `stokLogistik >= jumlahPengungsi * 0.5` => `Terkendali`; otherwise `Menunggu Bantuan` |
| BFS | Fewest edges/hops, not minimum km |
| Prim | Minimum spanning tree, not ordered vehicle route |
| Tests | JUnit 5 |

### State transition detail

When processing:
1. Request leaves Queue.
2. Posko is temporarily marked `Dalam Penyaluran` while the synchronous operation applies delivery.
3. Add requested kg.
4. Recalculate final status using the ratio rule.
5. Remove request from undo Stack.
6. Refresh BST and Hash Table.

The completed CLI operation ends with either `Terkendali` or `Menunggu Bantuan`, according to the threshold.

### Important Queue/Stack synchronization rule

Queue is FIFO, Stack is LIFO. Processing the oldest Queue item does not mean simply popping the Stack top. Remove the processed request ID from the Stack while preserving order, using a temporary stack/array and the manual primitive operations. After every operation, Queue and Stack must contain exactly the same pending request IDs.

## 3. AI-to-local development workflow

The AI assistant generates files in the requested relative paths. The team then arranges them in the local project directory and runs them in VS Code.

For each coding task:
1. Ask AI to implement a small, dependency-ready set of files.
2. Require full relative paths and complete file contents.
3. Copy/download files into the matching local directories.
4. Open the project root in VS Code.
5. Run `mvn test`.
6. Run `mvn package`.
7. Share actual compiler/test output for debugging.
8. Update this PLAN with verified progress.

Do not assume AI-generated content is already installed in the local project. Do not claim local execution unless a team member ran it.

## 4. Work breakdown

### Phase 0 — Finalize setup

- [ ] Confirm all four members have Java 21 and Maven installed.
- [ ] Create Git repository and agree on `main` / `develop` workflow.
- [ ] Create Maven scaffold with JUnit 5.
- [ ] Create exact package root `id.ac.sigap`.
- [ ] Create folder structure from PRD.
- [ ] Confirm Queue/Stack capacity (suggested 100).
- [ ] Agree on exact symmetric graph matrix values for `DataSeeder.java`.
- [ ] Verify empty Maven project with `mvn test`.

**Exit criteria:** Local Maven project builds, all members agree on package and shared contract.

### Phase 1 — Shared model, repository, and seeder

- [ ] Implement `Posko.java` using exact camelCase contract.
- [ ] Implement `PermintaanBantuan.java`.
- [ ] Implement `PoskoRepository.java` as single source of truth.
- [ ] Implement `DataSeeder.java` with 12–15 deterministic Posko.
- [ ] Put six graph vertices and one symmetric 6×6 matrix in `DataSeeder.java`.
- [ ] Validate unique codes and all required fields.
- [ ] Add tests for seed records, graph dimensions, and symmetry.

**Exit criteria:** All modules can consume the same models and deterministic data.

### Phase 2 — Manual structures foundation

Owner: Anggota 1 (coordinate with all members)

- [ ] Implement generic `ManualQueue<T>` using circular array.
- [ ] Implement `enqueue`, `dequeue`, `peek`, `isEmpty`, `isFull`, `size`.
- [ ] Implement generic `ManualStack<T>` using array.
- [ ] Implement `push`, `pop`, `peek`, `isEmpty`, `isFull`, `size`.
- [ ] Define controlled overflow/underflow behavior.
- [ ] Test empty, full, wrap-around, FIFO, and LIFO.
- [ ] Ensure no `ArrayDeque`, `Deque`, or `java.util.Stack` is used.

**Exit criteria:** Primitive operations work and are explainable in code review/presentation.

### Phase 3 — Module 1: validation, request flow, recursion, Set

Owner: Anggota 1

- [ ] Implement character-by-character `KodePoskoValidator`.
- [ ] Validate that code exists in repository.
- [ ] Implement request creation and input validation.
- [ ] Enqueue request and push undo history atomically.
- [ ] Implement FIFO processing and stock increment.
- [ ] Apply final status ratio `0.5 kg × jumlahPengungsi`.
- [ ] Remove processed request from Stack without breaking LIFO order.
- [ ] Implement undo latest pending request and remove matching Queue item.
- [ ] Implement recursive total pengungsi.
- [ ] Implement unique kecamatan Set.
- [ ] Add tests for queue/stack synchronization and all edge cases.

**Exit criteria:** Queue and Stack always contain the same pending request IDs; processing updates canonical Posko and indexes.

### Phase 4 — Module 2: sorting, searching, benchmark

Owner: Anggota 2

- [ ] Implement Quick Sort by refugee count descending.
- [ ] Implement Shell Sort by stock ascending.
- [ ] Implement Binary Search by exact code after sorting.
- [ ] Implement Linear Search by case-insensitive location substring.
- [ ] Generate 500 benchmark records with unique codes and fixed seed.
- [ ] Compare equivalent data copies and exclude setup from timing.
- [ ] Use `System.nanoTime()` and report average ms.
- [ ] Add tests for empty/singleton lists, ties, sorted/reverse order, and not found.

**Exit criteria:** Sorting/searching results are correct and repository order is preserved.

### Phase 5 — Module 3: BST and Hash Table

Owner: Anggota 3

- [ ] Implement custom BST node and insert by `(stokLogistik, kodePosko)`.
- [ ] Implement in-order traversal.
- [ ] Implement leftmost/minimum-stock lookup.
- [ ] Implement custom hash table with capacity 23.
- [ ] Implement ASCII-sum hash function and Linear Probing.
- [ ] Implement lookup and upsert.
- [ ] Handle collisions and full-table condition.
- [ ] Coordinate rebuild/upsert with Module 1.
- [ ] Add tests for equal stock, collisions, update, missing key, empty tree/table.

**Exit criteria:** BST and Hash Table reflect the latest canonical Posko records.

### Phase 6 — Module 4: graph

Owner: Anggota 4

- [ ] Read vertex labels and matrix only from `DataSeeder.java`.
- [ ] Implement BFS with predecessor reconstruction.
- [ ] Implement recursive DFS.
- [ ] Detect unreachable vertices / components.
- [ ] Implement Prim MST from vertex 0.
- [ ] Handle disconnected graph.
- [ ] Add tests for direct/multi-hop paths, unreachable destination, connected and disconnected MST.
- [ ] Verify BFS label says minimum hops and Prim label says minimum spanning network.

**Exit criteria:** All graph algorithms use the same centralized matrix and correctly explain their outputs.

### Phase 7 — CLI and integration

Coordinator: Anggota 1, all members contribute

- [ ] Implement `Main.java`.
- [ ] Implement `MenuController.java`.
- [ ] Connect startup to `DataSeeder` and repository.
- [ ] Connect all four modules to menu actions.
- [ ] Ensure no module has another `main`.
- [ ] Verify invalid CLI input returns safely to menu.
- [ ] Verify processing updates Posko, BST, and Hash Table.
- [ ] Verify undo removes only newest pending request.
- [ ] Verify sorting uses copies.
- [ ] Verify graph outputs and labels are accurate.
- [ ] Run full test suite and end-to-end scenario.

**Exit criteria:** All menu options work together in one CLI program.

### Phase 8 — Local verification and submission

- [ ] Place all AI-generated files in the local directory using PRD paths.
- [ ] Open project root in VS Code.
- [ ] Run `mvn clean test`.
- [ ] Run `mvn package`.
- [ ] Fix all compilation and test failures.
- [ ] Run benchmark and record machine/JDK context.
- [ ] Review all shared names and method signatures.
- [ ] Remove unused code and placeholders.
- [ ] Write README run instructions and known limitations.
- [ ] Prepare demonstration scenario and algorithm explanations.
- [ ] Tag final commit.

**Exit criteria:** Local build and tests pass; code and documentation match.

---

## 5. Ownership

| Member | Main ownership | Integration dependency |
|---|---|---|
| Anggota 1 | Module 1, manual Queue/Stack, Main/menu | All modules; Module 3 index refresh |
| Anggota 2 | Module 2 sorting/searching/benchmark | Shared Posko and repository |
| Anggota 3 | Module 3 BST/Hash | Module 1 updates and shared repository |
| Anggota 4 | Module 4 graph | `DataSeeder.java` graph contract |

Shared files (`Posko`, `PermintaanBantuan`, `DataSeeder`, `PoskoRepository`) should be agreed before parallel implementation.

## 6. Suggested Git branches

- `main`
- `develop`
- `feature/shared-model-seeder`
- `feature/manual-queue-stack`
- `feature/module1-request-flow`
- `feature/module2-sort-search`
- `feature/module3-tree-hash`
- `feature/module4-graph`
- `feature/cli-integration`

Commit examples:
- `feat(structures): implement manual circular queue`
- `feat(structures): implement manual array stack`
- `feat(module1): add request processing and undo`
- `feat(module2): implement quick sort and shell sort`
- `feat(module3): add stock BST and linear probing hash`
- `feat(module4): implement BFS DFS and Prim`
- `docs: update SIGAP development plan`

## 7. End-to-end test scenario

1. Start SIGAP and verify 12–15 Posko load.
2. Verify graph matrix has six vertices and is symmetric.
3. Input malformed code; confirm rejection and no state mutation.
4. Input valid existing code with `25.5` kg; confirm Queue enqueue and Stack push.
5. Input a second valid request.
6. Undo; confirm only the second/latest pending request is removed.
7. Process remaining request; confirm oldest request dequeued.
8. Confirm stock increases by requested kg.
9. Confirm final status follows `stokLogistik >= jumlahPengungsi * 0.5`.
10. Confirm processed request is removed from Stack history.
11. Search updated Posko through Binary Search and Hash Table.
12. Display BST in-order; confirm stock ascending and leftmost is minimum.
13. Run Quick Sort and Shell Sort; verify order.
14. Run recursive total and compare with manual sum.
15. Display unique kecamatan.
16. Run BFS and verify minimum hops.
17. Run DFS and inspect unreachable vertices.
18. Run Prim; if connected, verify five selected edges.
19. Run benchmark and confirm equivalent input datasets.

## 8. Session handoff

Update at the end of each work session.

### Current status



### Prompt to resume in a new AI session

```text
We are continuing SIGAP (Sistem Informasi Graf & Alokasi Posko).
Read CLAUDE.md, PRD.md, and PLAN.md before coding.
CLAUDE.md contains binding coding rules; PRD.md is the requirements
and data-contract source; PLAN.md contains current progress and next tasks.

The confirmed decisions include Java 21 + Maven, manual array-based
Queue and Stack (no ArrayDeque or java.util.Stack), stock increment
when a request is dequeued/processed, final status based on
stokLogistik >= jumlahPengungsi * 0.5, minimum-stock BST leftmost node,
and a single graph matrix source in DataSeeder.java.

The AI generates files with the required relative paths; the team
then places them in the local project and tests in VS Code. Do not
claim local files were created or tests passed unless verified.
Continue from the next unchecked task in PLAN.md. Preserve the
camelCase Posko contract and avoid architectural drift.
```

---

## 9. Change log

| Date | Change |
|---|---|
| 2026-12-02 | Initial SIGAP baseline; confirmed manual structures, stock/status rule, BST criticality, centralized graph seeding, and AI-to-local workflow. |
| 2026-12-02 | Phase 0/1 digenerate (belum diverifikasi lokal): pom.xml, model, repository, seeder 15 posko + graph 6x6, kapasitas Queue/Stack 100. 
| 2026-12-02 | Kontrak antarmuka modul v1 dibekukan (Section 10); `maven.compiler.release` diubah ke 25 secara sengaja; Phase 2 (ManualQueue/ManualStack) selesai dan lulus test. |

## 10. Frozen interface contract (v1)

Kontrak ini mengikat semua anggota. **Perubahan signature publik, penambahan method
publik pada kelas di bawah, atau perubahan tanggung jawab antar kelas hanya boleh
dilakukan dengan:** (1) mengajukan perubahan beserta alasannya, (2) persetujuan
keempat anggota, (3) memperbarui section ini dan Change log pada commit yang sama
dengan perubahan kode. Jangan mengubah signature secara diam-diam.

### 10.1 Data layer (sudah diimplementasikan)

| Kelas | API publik |
|---|---|
| `DataSeeder` | `JUMLAH_VERTEX`, `buatDaftarPosko()`, `buatRepositorySeed()`, `getNamaVertex()`, `getMatriksJarak()` (deep copy) |
| `PoskoRepository` | `tambah(Posko)`, `cariByKode(String)`, `adaKode(String)`, `getDaftarPosko()` (unmodifiable), `salinDaftarPosko()`, `jumlahPosko()`, `isEmpty()` |

### 10.2 Modul 1: Anggota 1 (`id.ac.sigap.module1`)

| Kelas | Signature publik |
|---|---|
| `KodePoskoValidator` | `static boolean validasiKodePosko(String)` (karakter demi karakter, tanpa regex) |
| `KecamatanRegistry` | `KecamatanRegistry()`, `void daftarkan(String kecamatan)`, `Set<String> getWilayahUnik()` |
| `AntreanService` | `AntreanService(PoskoRepository, IndexService, KecamatanRegistry)`; `boolean tambahAntrean(PermintaanBantuan)`; `Optional<PermintaanBantuan> prosesAntrean()`; `boolean undoInputTerakhir()`; `int jumlahPending()`; `static int hitungTotalPengungsiRekursif(List<Posko>, int)`; `long buatRequestIdBerikutnya()`; `List<PermintaanBantuan> daftarPending()` |

Aturan:
- `AntreanService` memiliki `ManualQueue<PermintaanBantuan>` dan `ManualStack<PermintaanBantuan>` (kapasitas 100).
- `tambahAntrean` memeriksa kapasitas kedua struktur sebelum mengubah state, memvalidasi ulang format dan keberadaan kode, lalu memanggil `KecamatanRegistry.daftarkan`. Mengembalikan `false` jika ditolak/penuh tanpa mengubah state.
- Pesan kegagalan spesifik dibuat `MenuController` lewat validasi sebelum memanggil service.
- `Main` mendaftarkan kecamatan seluruh Posko seed ke `KecamatanRegistry` saat startup.
- `prosesAntrean` mengikuti FR-06; setelah stok berubah memanggil `IndexService.perbarui`.
- `requestId` positif, unik, dan tidak dipakai ulang.

### 10.3 Modul 2: Anggota 2 (`id.ac.sigap.module2`)

| Kelas | Signature publik |
|---|---|
| `SortSearchService` | `void quickSortByPengungsi(List<Posko>, int low, int high)`; `void shellSortByStok(List<Posko>)`; `int binarySearchByKode(List<Posko>, String)` (indeks, -1 jika tidak ada); `List<Posko> linearSearchByLokasi(List<Posko>, String)` |
| `BenchmarkService` | `BenchmarkResult jalankanBenchmark()`; nested `record BenchmarkResult(int jumlahData, int jumlahPengulangan, double rataQuickSortMs, double rataShellSortMs)` |

Aturan: semua operasi bekerja pada salinan list; urutan repository tidak boleh berubah. Data benchmark terpisah dari repository.

### 10.4 Modul 3: Anggota 3 (`id.ac.sigap.module3`)

| Kelas | Signature publik |
|---|---|
| `PoskoBST` | `void insertBST(Posko)`; `List<Posko> tampilInOrderBST()`; `Optional<Posko> cariPoskoStokMinimum()`; `void kosongkan()` |
| `PoskoHashTable` | `boolean insertHash(Posko)` (upsert; `false` jika tabel penuh); `Optional<Posko> lacakPoskoHash(String)` |
| `IndexService` | `IndexService(PoskoRepository)` (langsung membangun indeks); `void bangunUlang()`; `void perbarui(Posko)`; `List<Posko> tampilInOrderBST()`; `Optional<Posko> cariPoskoStokMinimum()`; `Optional<Posko> lacakPoskoHash(String)` |

Aturan: kunci BST `(stokLogistik, kodePosko)`; Hash kapasitas 23, jumlah ASCII mod 23, Linear Probing. `bangunUlang()` mengosongkan BST lalu mengisi ulang dari `repository.getDaftarPosko()` dan meng-upsert semua ke Hash. `perbarui(Posko)` = upsert Hash + bangun ulang BST. CLI hanya memegang `IndexService`.

### 10.5 Modul 4: Anggota 4 (`id.ac.sigap.module4`)

| Kelas | Signature publik |
|---|---|
| `PoskoGraph` | `PoskoGraph()` (memuat dari `DataSeeder`); `double[][] initMatriksPosko()`; `Optional<List<Integer>> telusurJalurBFS(int, int)`; `List<Integer> cekKoneksiDFS(int)`; `MstResult hitungRuteKonvoiMST(int)`; `List<Integer> cariTidakTerjangkau(int)`; `String getLabel(int)` |
| nested record | `record Sisi(int dari, int ke, double jarakKm)`; `record MstResult(boolean lengkap, List<Sisi> sisi, double totalKm)` |

Aturan: matriks dan label hanya dari `DataSeeder.getMatriksJarak()` / `getNamaVertex()`. BFS memakai `ManualQueue<Integer>` kapasitas 6 (hop minimum, bukan km). Prim = jaringan rentang minimum, bukan rute kendaraan. Indeks vertex di luar 0–5 ditolak dengan `IllegalArgumentException`.

### 10.6 Urutan integrasi

1. Anggota 3 mendorong `PoskoBST`, `PoskoHashTable`, `IndexService` ke `develop` lebih dulu.
2. Anggota 1 melakukan rebase dari `develop`, lalu mengerjakan `AntreanService`.
3. Modul 2 dan Modul 4 berjalan paralel tanpa menunggu.
4. `Main` dan `MenuController` (Phase 7) hanya setelah semua modul ter-merge dan `mvn clean test` hijau.