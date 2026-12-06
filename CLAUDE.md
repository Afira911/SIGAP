# CLAUDE.md
# Sistem Informasi Graf & Alokasi Posko (SIGAP)

> Dokumen ini adalah aturan utama untuk AI coding assistant. Baca sebelum membuat atau mengubah file. `PRD.md` adalah sumber kebutuhan produk dan kontrak teknis; `PLAN.md` adalah sumber urutan kerja dan status progres.

## What this project does

SIGAP (Sistem Informasi Graf & Alokasi Posko) adalah aplikasi Java berbasis CLI untuk mensimulasikan pengelolaan posko bencana, permintaan bantuan logistik, pemantauan stok, prioritas pengungsi, dan konektivitas jalur distribusi.

SIGAP dibuat sebagai proyek akademik untuk mendemonstrasikan struktur data dan algoritma sesuai RPS. Aplikasi bukan sistem operasional kebencanaan nyata. Seluruh data lokasi, stok, pengungsi, dan jarak graph merupakan data simulasi.

Alur utamanya: memuat data dummy, menerima permintaan bantuan, memvalidasi kode posko, memasukkan permintaan ke Queue dan Stack manual, memproses antrean FIFO, memperbarui data posko dan indeks, lalu menyediakan sorting, searching, BST, hash table, BFS, DFS, dan Prim MST.

## AI-assisted file generation workflow

AI menghasilkan file kode dan dokumentasi sesuai struktur proyek. Hasilnya kemudian diunduh/diekspor, diperiksa, dan disusun ulang ke direktori proyek lokal untuk diuji melalui Visual Studio Code.

Aturan kerja:
1. Jangan menganggap file sudah berada di komputer lokal hanya karena AI telah menghasilkan isi file.
2. Saat diminta menghasilkan kode, sebutkan path relatif lengkap untuk setiap file, misalnya `src/main/java/id/ac/sigap/structures/ManualQueue.java`.
3. Buat file secara bertahap sesuai dependency; jangan menghasilkan seluruh proyek sekaligus sebelum kontrak bersama disepakati.
4. Jangan mengarang bahwa file telah dibuat, dipindahkan, atau diuji di VS Code.
5. Sertakan instruksi penempatan file dan perintah build/test yang relevan.
6. Setelah file dipindahkan ke local workspace, verifikasi dengan `mvn test` dan `mvn package`.
7. Jangan membuat file tambahan di luar struktur yang disepakati tanpa alasan dan persetujuan.

## Tech stack

| Area | Standard |
|---|---|
| Language | Java 25 |
| Build | Maven |
| IDE / local test | Visual Studio Code |
| Runtime | Java 25+ |
| Interface | Console / CLI |
| Main data store | `ArrayList<Posko>` |
| Queue | Custom manual circular array |
| Stack | Custom manual array |
| Unique kecamatan | `LinkedHashSet<String>` |
| BST | Custom implementation |
| Hash table | Custom array + Linear Probing |
| Graph | Custom `double[6][6]` adjacency matrix |
| Graph seed | Centralized in `DataSeeder.java` |
| Testing | JUnit 5 |
| Encoding | UTF-8 |
| Version control | Git |

Do not use `ArrayDeque`, `java.util.Stack`, `Queue` implementations from Java Collections, or third-party libraries to implement the required Queue and Stack. Do not use a database, web framework, GUI framework, ORM, or unrelated dependency unless explicitly approved.

## Architecture at a glance

Use a small modular architecture:

- `app`: application entry point and CLI menu.
- `model`: shared domain objects and request model.
- `data`: deterministic dummy records, graph matrix, and in-memory repository.
- `structures`: manual circular Queue and manual Stack (`ManualQueue`, `ManualStack`).
- `module1`: character validation, request flow (`AntreanService`), recursion, unique kecamatan Set.
- `module2`: Quick Sort, Shell Sort, Binary Search, Linear Search, benchmark.
- `module3`: BST and Hash Table.
- `module4`: adjacency matrix access, BFS, DFS, Prim MST.
- `util`: console input and formatting helpers.

The four coursework modules remain distinct. Shared models and seed data must not be duplicated.

### Source of truth and indexes

`PoskoRepository` owns the authoritative `ArrayList<Posko>`. BST and Hash Table are derived indexes:
- BST key: `(stokLogistik, kodePosko)` ascending.
- Hash Table key: `kodePosko`.
- Sorting/searching for display should use copies unless explicitly specified.
- Graph topology is a separate six-vertex simulated road network, not the master posko repository.

After stock changes, update or rebuild BST and update the Hash Table. Do not let derived indexes become stale.

## Shared data contract

Use Java camelCase consistently for all model attributes, variables, and method names. The old snake_case field spelling is superseded by this contract.

`Posko` must contain these exact Java attributes and types:

| Attribute | Java type | Rule |
|---|---|---|
| `kodePosko` | `String` | `PSK-WIL-NNN`, exactly 11 chars |
| `namaLokasi` | `String` | Non-empty |
| `kecamatan` | `String` | One of five allowed values |
| `jumlahPengungsi` | `int` | `>= 0` |
| `stokLogistik` | `double` | finite, `>= 0`, unit kg |
| `status` | `String` | One of the three allowed statuses |

Allowed kecamatan: `Pangalengan`, `Ciwidey`, `Majalaya`, `Rancaekek`, `Lembang`.

Allowed status: `Menunggu Bantuan`, `Dalam Penyaluran`, `Terkendali`.

`PermintaanBantuan` is a separate request object with:
- `long requestId`
- `String kodePosko`
- `double jumlahBantuanKg`
- `LocalDateTime createdAt`

A request references a posko by code, not by storing a detached mutable copy.

## Conventions

### Java style

- Java 25, Maven, UTF-8.
- `camelCase` variables, fields, and methods; `PascalCase` classes; `UPPER_SNAKE_CASE` constants.
- Lowercase package names.
- Four spaces for indentation.
- Private fields; expose necessary getters/setters.
- Use meaningful names and focused methods.
- Avoid abstractions that do not improve clarity or testability.
- Use `double` for `stokLogistik` and `jumlahBantuanKg` as required by the project contract.
- Validate all numeric inputs with `Double.isFinite(value)` and range checks.
- Use `System.nanoTime()` for elapsed-time benchmarks.

### Error handling and CLI

- User-facing text is Indonesian.
- Invalid input must show a concise, useful message and return to the menu.
- Never terminate the application because of malformed input.
- Validate before changing state.
- Catch exceptions only where a useful recovery action is possible; do not silently swallow errors.
- Do not print stack traces during normal CLI operation.
- Keep input parsing separate from business logic.
- Gnerate code without throwable method result is ignored

### Manual Queue and Stack requirements

Implement both structures from scratch. Their public primitive operations must be explicit and testable.

**Manual Queue**
- Use a fixed-size circular array.
- Required operations: `enqueue`, `dequeue`, `peek`, `isEmpty`, `isFull`, and `size`.
- Maintain `front`, `rear`, and `size` (or an equally clear invariant).
- `enqueue` on full queue must return a controlled failure or throw a documented custom exception.
- `dequeue` / `peek` on empty queue must be handled safely.
- Preserve FIFO order, including after wrap-around.

**Manual Stack**
- Use a fixed-size array.
- Required operations: `push`, `pop`, `peek`, `isEmpty`, `isFull`, and `size`.
- Maintain a `top` index with a clearly documented empty value, preferably `-1`.
- `push` on full stack and `pop` / `peek` on empty stack must be handled safely.
- Preserve LIFO order.

Do not substitute Java collection classes for the internal implementation. A temporary Java array may be used when rebuilding stack history, but Queue and Stack behavior must still be performed through their own primitive operations.

### Data integrity and state transitions

- `kodePosko` is unique and immutable after creation.
- A request must reference an existing posko.
- `jumlahBantuanKg` must be finite and greater than zero.
- `stokLogistik` must remain finite and non-negative.
- Main repository is the only source of truth.
- On processing, add the request amount to `stokLogistik`.
- After the stock update, determine final status using:
  `stokLogistik >= jumlahPengungsi * 0.5`
  - true: `Terkendali`
  - false: `Menunggu Bantuan`
- `Dalam Penyaluran` may be used as a transient state during processing, but the completed synchronous CLI operation must end with the threshold-derived status above.
- For zero pengungsi, the formula evaluates as controlled when stock is non-negative.
- Refresh BST and Hash Table after the canonical Posko object is updated.
- Keep kecamatan Set unique.

### Undo synchronization

- Undo only removes the newest request that is still pending.
- A request already processed cannot be undone.
- Queue is FIFO while undo history is LIFO. When a request is processed from the Queue, remove its matching record from the Stack without changing the relative order of the remaining records. A valid approach is to pop all stack items into a temporary manual stack/array, omit the processed request ID, then push the remaining items back in the correct order.
- Do not fake undo by merely popping the stack while leaving the queue unchanged.
- Ensure queue and stack represent the same set of pending request IDs after every operation.

## Algorithm correctness rules

- **Quick Sort:** `jumlahPengungsi` descending; tie-break `kodePosko` ascending.
- **Shell Sort:** `stokLogistik` ascending; tie-break `kodePosko` ascending.
- **Binary Search:** input must be sorted by `kodePosko` ascending.
- **Linear Search:** case-insensitive substring matching on `namaLokasi`.
- **BST:** composite key `(stokLogistik, kodePosko)` ascending. Leftmost node is minimum stock.
- **Hash Table:** key `kodePosko`; ASCII sum modulo prime capacity 23; Linear Probing; update existing key rather than duplicate it; detect full table.
- **BFS:** minimum number of edges/hops, not minimum km.
- **DFS:** recursively visit reachable vertices and identify disconnected vertices/components.
- **Prim:** minimum spanning tree of a connected weighted undirected graph; not a shortest vehicle itinerary. Detect disconnected graphs.
- **Benchmark:** same generated dataset for both algorithms, setup excluded from timed region, `System.nanoTime()`, repeated runs/average where practical.

## Avoid

- Duplicate `Posko` models, duplicate repositories, or multiple master lists.
- Replacing manual Queue/Stack with `ArrayDeque` or `java.util.Stack`.
- Replacing required algorithms with library sort/search/graph implementations.
- Over-engineering, unnecessary frameworks, excessive interfaces, factories, or dependency injection.
- Repeated business rules in multiple modules.
- Generic comments, empty placeholder methods, fake benchmark results, or TODOs presented as finished.
- Mixing menu I/O, validation, storage, and algorithms in one large class.
- Architectural drift: do not change data contract, module ownership, or stack/queue requirements without updating `PRD.md` and `PLAN.md`.

## Collaboration and integration

- All members use the same `Posko` and `PermintaanBantuan` classes.
- Public method signatures are frozen in `PLAN.md` Section 10. Do not change, add, or remove public methods without updating `PLAN.md` and getting approval from all members.
- Module 1 owns `Main` and menu orchestration; do not create multiple entry points.
- `DataSeeder.java` is the sole source for deterministic dummy Posko data and the six-vertex graph matrix.
- Each module returns data/results where practical; CLI handles display formatting.
- Use Git branches and integrate reviewed, compiling changes.
- Before every pull request and after each integration milestone, run `mvn clean test` and `mvn package`.

## Definition of done

A feature is complete only when it follows this document and `PRD.md`, handles normal and invalid cases, has relevant tests, does not break other modules, and passes Maven test/package. Update `PLAN.md` with verified progress.
