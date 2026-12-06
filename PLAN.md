# PLAN.md
# Development Plan & Session Handoff
## Sistem Informasi Graf & Alokasi Posko (SIGAP)

> Update dokumen ini pada akhir setiap sesi. Jangan menandai pekerjaan selesai tanpa file atau hasil test yang benar-benar diverifikasi.

- **Project:** Sistem Informasi Graf & Alokasi Posko (SIGAP)
- **Language:** Java 25
- **Build:** Maven
- **Local IDE:** Visual Studio Code
- **Current phase:**  Phase 0-8 selesai
- **Last updated:** 2026-12-06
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
| Language | Java 25 (`maven.compiler.release` = 25) |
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

- [x] Confirm all four members have JDK 25 and Maven installed (centang setelah keempat anggota mengonfirmasi `java -version` dan `mvn -v`).
- [x] Create Git repository and agree on `main` / `develop` workflow.
- [x] Create Maven scaffold with JUnit 5.
- [x] Create exact package root `id.ac.sigap`.
- [x] Create folder structure from PRD.
- [x] Confirm Queue/Stack capacity (suggested 100).
- [x] Agree on exact symmetric graph matrix values for `DataSeeder.java`.
- [x] Verify empty Maven project with `mvn test`.

**Exit criteria:** Local Maven project builds, all members agree on package and shared contract.

### Phase 1 — Shared model, repository, and seeder

- [x] Implement `Posko.java` using exact camelCase contract.
- [x] Implement `PermintaanBantuan.java`.
- [x] Implement `PoskoRepository.java` as single source of truth.
- [x] Implement `DataSeeder.java` with 12–15 deterministic Posko.
- [x] Put six graph vertices and one symmetric 6×6 matrix in `DataSeeder.java`.
- [x] Validate unique codes and all required fields.
- [x] Add tests for seed records, graph dimensions, and symmetry.

**Exit criteria:** All modules can consume the same models and deterministic data.

### Phase 2 — Manual structures foundation

Owner: Anggota 1 (coordinate with all members)

- [x] Implement generic `ManualQueue<T>` using circular array.
- [x] Implement `enqueue`, `dequeue`, `peek`, `isEmpty`, `isFull`, `size`.
- [x] Implement generic `ManualStack<T>` using array.
- [x] Implement `push`, `pop`, `peek`, `isEmpty`, `isFull`, `size`.
- [x] Define controlled overflow/underflow behavior.
- [x] Test empty, full, wrap-around, FIFO, and LIFO.
- [x] Ensure no `ArrayDeque`, `Deque`, or `java.util.Stack` is used.

**Exit criteria:** Primitive operations work and are explainable in code review/presentation.

### Phase 3 — Module 1: validation, request flow, recursion, Set

Owner: Anggota 1

- [x] Implement character-by-character `KodePoskoValidator`.
- [x] Validate that code exists in repository.
- [x] Implement request creation and input validation.
- [x] Enqueue request and push undo history atomically.
- [x] Implement FIFO processing and stock increment.
- [x] Apply final status ratio `0.5 kg × jumlahPengungsi`.
- [x] Remove processed request from Stack without breaking LIFO order.
- [x] Implement undo latest pending request and remove matching Queue item.
- [x] Implement recursive total pengungsi.
- [x] Implement unique kecamatan Set.
- [x] Add tests for queue/stack synchronization and all edge cases.

**Exit criteria:** Queue and Stack always contain the same pending request IDs; processing updates canonical Posko and indexes.

### Phase 4 — Module 2: sorting, searching, benchmark

Owner: Anggota 2

- [x] Implement Quick Sort by refugee count descending.
- [x] Implement Shell Sort by stock ascending.
- [x] Implement Binary Search by exact code after sorting.
- [x] Implement Linear Search by case-insensitive location substring.
- [x] Generate 500 benchmark records with unique codes and fixed seed.
- [x] Compare equivalent data copies and exclude setup from timing.
- [x] Use `System.nanoTime()` and report average ms.
- [x] Add tests for empty/singleton lists, ties, sorted/reverse order, and not found.

**Exit criteria:** Sorting/searching results are correct and repository order is preserved.

### Phase 5 — Module 3: BST and Hash Table

Owner: Anggota 3

- [x] Implement custom BST node and insert by `(stokLogistik, kodePosko)`.
- [x] Implement in-order traversal.
- [x] Implement leftmost/minimum-stock lookup.
- [x] Implement custom hash table with capacity 23.
- [x] Implement ASCII-sum hash function and Linear Probing.
- [x] Implement lookup and upsert.
- [x] Handle collisions and full-table condition.
- [x] Coordinate rebuild/upsert with Module 1.
- [x] Add tests for equal stock, collisions, update, missing key, empty tree/table.

**Exit criteria:** BST and Hash Table reflect the latest canonical Posko records.

### Phase 6 — Module 4: graph

Owner: Anggota 4

- [x] Read vertex labels and matrix only from `DataSeeder.java`.
- [x] Implement BFS with predecessor reconstruction.
- [x] Implement recursive DFS.
- [x] Detect unreachable vertices / components.
- [x] Implement Prim MST from vertex 0.
- [x] Handle disconnected graph.
- [x] Add tests for direct/multi-hop paths, unreachable destination, connected and disconnected MST.
- [x] Verify BFS label says minimum hops and Prim label says minimum spanning network.

**Exit criteria:** All graph algorithms use the same centralized matrix and correctly explain their outputs.

### Phase 7 — CLI and integration

Coordinator: Anggota 1, all members contribute

- [x] Implement `Main.java`.
- [x] Implement `MenuController.java`.
- [x] Connect startup to `DataSeeder` and repository.
- [x] Connect all four modules to menu actions.
- [x] Ensure no module has another `main`.
- [x] Verify invalid CLI input returns safely to menu.
- [x] Verify processing updates Posko, BST, and Hash Table.
- [x] Verify undo removes only newest pending request.
- [x] Verify sorting uses copies.
- [x] Verify graph outputs and labels are accurate.
- [x] Run full test suite and end-to-end scenario.

**Exit criteria:** All menu options work together in one CLI program.

### Phase 8 — Local verification and submission

- [x] Place all AI-generated files in the local directory using PRD paths.
- [x] Open project root in VS Code.
- [x] Run `mvn clean test`. (218 test, BUILD SUCCESS, 2026-12-06)
- [x] Run `mvn package`. (`target/sigap-0.1.0-SNAPSHOT.jar`, BUILD SUCCESS, 2026-12-06)
- [x] Fix all compilation and test failures. (tidak ada kegagalan pada run terakhir)
- [x] Run benchmark and record machine/JDK context. (i3-1215U, 7.7 GB, JDK 25.0.2; hasil di README)
- [x] Review all shared names and method signatures. (public API dicocokkan dengan §10, tidak ada selisih)
- [x] Remove unused code and placeholders. (tidak ada TODO/FIXME; setter `Posko` `setNamaLokasi`/`setKecamatan`/`setJumlahPengungsi` sengaja dipertahankan sebagai API model karena `Posko` file beku; 218 test hijau)
- [x] Write README run instructions and known limitations.
- [x] Prepare demonstration scenario and algorithm explanations.
- [x] Tag final commit.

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

## 8. Session Handoff

Update this section at the end of every work session. 

### Current Status

- Hasil `mvn clean test` terakhir yang dicatat: Tests run: 218, Failures: 0, Errors: 0, Skipped: 0, BUILD SUCCESS, 2026-12-06, Modul 1-4 dan CLI sudah di develope. 

### Repository Files (Baseline)

- `pom.xml`, `.gitignore`, `CLAUDE.md`, `PRD.md`, `PLAN.md`
- `model/Posko.java`, `model/PermintaanBantuan.java`
- `data/PoskoRepository.java`, `data/DataSeeder.java`
- `structures/ManualQueue.java`, `structures/ManualStack.java`
- `module1/KodePoskoValidator.java`, `module1/KecamatanRegistry.java`, `module4/PoskoGraph.java`
- `module2/SortSearchService.java`, `module2/BenchmarkService.java`
- `module3/PoskoBST.java`, `module3/PoskoHashTable.java`, `module3/IndexService.java`
- `module4/PoskoGraph.java`
- `app/Main.java`, `app/MenuController.java`
- `util/ConsoleInput.java`, `util/DisplayFormatter.java`
- Tests: `DataSeederTest`, `PoskoRepositoryTest`, `ManualQueueTest`, `ManualStackTest`, `KodePoskoValidatorTest`, `KecamatanRegistryTest`, `SortSearchServiceTest`, `BenchmarkServiceTest`, `PoskoBSTTest`, `PoskoHashTableTest`, `IndexServiceTest`, `MenuControllerTest.java`, `ConsoleInputTest.java`, `DisplayFormatterTest.java`

### Confirmed Decisions (Cumulative)

- Project name: SIGAP. Java 25 + Maven (release 25) + CLI + in-memory storage + JUnit 5.
- Queue/Stack must be implemented manually from scratch, with a default capacity of 100. The Queue (FIFO) and Stack (LIFO) must always contain the **same pending IDs**.
- Processing = dequeue + increase stock. Final status: `stokLogistik >= jumlahPengungsi * 0.5` → `Terkendali` (Under Control); otherwise, `Menunggu Bantuan` (Awaiting Assistance). This rule must exist only in `Posko.tentukanStatusAkhir(...)`; do not duplicate it in other modules.
- Posko code format: `PSK-WIL-NNN`, where WIL = PGL/CWD/MJL/RCK/LMB. 
- The critical Posko is the one with the minimum stock = the leftmost node in the BST.
- The Graph (matrix and labels) must come exclusively from `DataSeeder`.

### Interface Contract

**Section 10 is binding.** Any changes must go through a PLAN update and approval from all 4 team members.

### Seed Reference Data (For Testing; Must Not Be Changed)

| Fact | Value |
|---|---|
| Number of seeded Posko | 15 (3 per district); 7 `Menunggu Bantuan`, 8 `Terkendali` |
| Total evacuees | 4560 |
| Minimum stock | 25.0, only `PSK-CWD-012` |
| Duplicate stock values | 120.0 at `PSK-MJL-003` and `PSK-RCK-014` |
| Ratio boundary | `PSK-LMB-005` is exactly at the threshold (Terkendali); `PSK-LMB-010` is slightly below it (Menunggu Bantuan) |
| BFS 1→3 / 2→5 | `[1,0,3]` / `[2,0,5]` |
| DFS from 0 | Reaches 6 vertices |
| Prim from 0 | 5 edges: 0-5 (16.5), 0-4 (17.0), 4-3 (14.5), 0-2 (37.0), 2-1 (29.0); total **114.0 km** |

### Work Distribution

| Member | Branch | Files (`src/main/java/id/ac/sigap/...`) | Dependencies | Push Order |
|---|---|---|---|---|
| 3 | `feature/module3-tree-hash` | `module3/PoskoBST`, `PoskoHashTable`, `IndexService` | Posko, PoskoRepository | **First (Day 1)** |
| 2 | `feature/module2-sort-search` | `module2/SortSearchService`, `BenchmarkService` | Posko, PoskoRepository | Flexible |
| 4 | `feature/module4-graph` | `module4/PoskoGraph` | DataSeeder, ManualQueue | Flexible |
| 1 (A) | `feature/module1-request-flow` | `module1/KodePoskoValidator`, `module1/KecamatanRegistry` (+ test) | Posko | Flexible |
| 1 (B) | Same branch | `module1/AntreanService` lengkap (termasuk `hitungTotalPengungsiRekursif`, `buatRequestIdBerikutnya()`, `daftarPending()`). Catatan: class ini tidak bisa dikompilasi sebelum `IndexService` ada, jadi seluruh isinya dikerjakan di tahap ini | **IndexService in `develop`** | After Member 3 merges |
| 1 (C) | `feature/cli-integration` | `app/Main`, `app/MenuController`, `util/*` | All modules merged | Last |

Tests for each file must be located in `src/test/java/id/ac/sigap/<module>/` (not in `src/main`).

### Rules for All Team Members

1. Read `CLAUDE.md`, `PRD.md`, and `PLAN.md` (especially Section 10) before writing any code.
2. Only modify files belonging to your own module. The following files must not be modified: `Posko`, `PermintaanBantuan`, `DataSeeder`, `PoskoRepository`, `ManualQueue`, and `ManualStack`. If changes are needed, submit a request to the coordinator.
3. Method signatures must match Section 10 **exactly**. Adding public methods outside the contract is prohibited. Satu-satunya pengecualian adalah konstruktor package-private untuk test di Section 10.5.
4. There must be only one `main` method, located in `Main.java` (Phase 7). No additional `main` methods are allowed in individual modules.
5. Do not use `ArrayDeque`, `java.util.Stack`, built-in sorting/searching/graph libraries, new dependencies, or duplicate `Posko` or repository implementations.
6. Use camelCase. All user-facing text must be in Indonesian. Use `Double.isFinite` for numeric validation. Never silently swallow exceptions.
7. Sorting/searching/display operations must work on copies (`salinDaftarPosko()`), never modifying the repository's original order.
8. Whenever stock changes, the indexes (BST/Hash) must also be updated. Never leave stale indexes.
9. Never claim that something has been tested without providing your own `mvn clean test` output. Never fabricate benchmark results.
10. Every class must have unit tests covering normal cases, empty cases, boundary conditions, and invalid inputs.

### Git Workflow

```powershell
git clone https://github.com/Afira911/SIGAP.git
git checkout develop; git pull
git checkout -b <member-branch-name>
# Work on your assigned module; then:
mvn clean test            # Must show BUILD SUCCESS before pushing
git add .
git commit -m "feat(<module>): <summary>"
git push -u origin <member-branch-name>
```

Commit message examples:

- `feat(module3): add stock BST and linear probing hash`
- `feat(module2): implement sorting and searching algorithms`

### Checklist Before Opening a PR

- [ ] `mvn clean test` shows BUILD SUCCESS on your own computer (paste the "Tests run" summary into the PR description).
- [ ] Method signatures match Section 10 exactly.
- [ ] No files outside your assigned module have been modified (`git status` has been checked).
- [ ] No additional `main` methods, TODOs, dead code, or placeholders.
- [ ] Tests are located in `src/test/java`, and the test count has increased from the baseline.
- [ ] Empty cases, boundary conditions, and invalid inputs are covered.

### Integration Sequence

1. Member 3 merges Module 3 into `develop` first and notifies the group.
2. Member 1 performs `git rebase develop` and then completes `AntreanService`.
3. Modules 2 and 4 can be merged at any time after their tests pass.
4. After all four modules have been merged, the coordinator ensures that `develop` passes all tests. Member 1 then works on the CLI (Phase 7).
5. Phase 8: Complete the 19-step scenario (Section 7), run `mvn package`, prepare the README, merge into `main`, and create the `v0.1.0` tag.

### Next Actions

### Prompt for Starting a New AI Session (For Each Team Member)

```text
We are working on SIGAP (Disaster Relief Post Coordination and Allocation Information System), built with Java 25 + Maven + CLI.
Read CLAUDE.md, PRD.md, and PLAN.md before writing any code.

I am Member [N], working on [MODULE] in branch [BRANCH-NAME].
The files I am allowed to create are: [LIST OF FILES FROM THE WORK DISTRIBUTION TABLE].

Strict rules:
- Public method signatures must match PLAN Section 10 EXACTLY. Do not add or modify them.
- Do not modify Posko, PermintaanBantuan, DataSeeder, PoskoRepository, ManualQueue, or ManualStack.
- Do not use ArrayDeque, java.util.Stack, built-in sorting/searching/graph libraries, or new dependencies.
- Write the complete relative path above every file; tests must be placed in src/test/java/id/ac/sigap/<module>/.
- Write complete files, without TODOs or abbreviations. Create files incrementally according to their dependencies.
- Do not claim that files have been created or tests have passed; I will paste the output of mvn clean test.
- Use the seed reference data in PLAN Section 8 for expected test values.

Start with the first task assigned to me in the work distribution table.
```

---

## 9. Change log

| Date | Change |
|---|---|
| 2026-12-02 | Inisialisasi baseline SIGAP; penyelesaian Phase 0–2; pembekuan kontrak antarmuka v1 (Section 10); migrasi Java 25; implementasi ManualQueue dan ManualStack; serta push ke GitHub. |
| 2026-12-03 | Session handoff diperbarui untuk delegasi paralel Phase 3–6: pembagian kerja, aturan, alur Git, data acuan seed, dan prompt sesi AI per anggota. |
| 2026-12-03 | Code fence section 8 ditutup, `AntreanService` dikerjakan seluruhnya di tahap B, klarifikasi `binarySearchByKode` (§10.3) dan konstruktor test `PoskoGraph` (§10.5). Tidak ada perubahan signature publik. |
| 2026-12-06 | Modul 2 dan 3 sudah dikerjakan oleh anggota ke-2 (Difa) dan ke-3 (Ali), keduanya berhasil ter-merge, develop disamakan dengan main, dan PR #3 sempat menghapus develop (sudah dipulihkan). |
| 2026-12-06 | Modul 1 tahap A ter-merge (PR #5). Status PLAN diperbarui; `pom.xml` diseragamkan ke Java 25 lewat satu properti. Tidak ada perubahan signature publik. |
| 2026-12-06 | Modul 4 dan Modul 1 tahap B ter-merge; develop hijau (162 test). |
| 2026-12-06 | Phase 8 sebagian: `mvn clean test` (218 test) dan `mvn package` hijau; demo CLI manual (menu 1-6) dijalankan; benchmark 500 data, 20 pengulangan: Quick Sort 0.160 ms, Shell Sort 0.501 ms. Tidak ada perubahan signature publik. |
| 2026-12-06 | Phase 7 selesai: Main, MenuController, util; semua modul terhubung. develop hijau (218 test). Tidak ada perubahan signature publik. |


## 10. Frozen interface contract (v1)

Kontrak ini mengikat semua anggota. Perubahan signature publik, penambahan method
publik pada kelas di bawah, atau perubahan tanggung jawab antar kelas hanya boleh
dilakukan dengan: (1) mengajukan perubahan beserta alasannya, (2) persetujuan
keempat anggota, (3) memperbarui section ini dan Change log pada commit yang sama
dengan perubahan kode. Jangan mengubah signature secara diam-diam.

### 10.1 Data layer 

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

Klarifikasi `binarySearchByKode` (2026-12-03): prasyaratnya adalah list sudah terurut naik menurut `kodePosko`. Method ini **tidak** mengurutkan. Pemanggil (`MenuController`, test) menyiapkan salinan terurut lewat `repository.salinDaftarPosko()` lalu `salinan.sort(Comparator.comparing(Posko::getKodePosko))`. Penggunaan `List.sort` hanya diizinkan untuk menyiapkan prasyarat ini, karena Quick Sort, Shell Sort, Binary Search, dan Linear Search tetap wajib manual. Kontrak tidak menyediakan method sort-by-kode.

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

Klarifikasi untuk test (2026-12-03): graf seed selalu terhubung, sehingga kasus graf terputus (BFS tidak terjangkau, Prim `lengkap = false`) tidak bisa dites dari seed. Karena itu `PoskoGraph` boleh memiliki **konstruktor package-private** `PoskoGraph(double[][] matriks, String[] label)` yang hanya dipakai di `src/test`. Konstruktor ini bukan API publik, `DataSeeder` tidak diubah, dan kode produksi tetap memakai `PoskoGraph()`.
