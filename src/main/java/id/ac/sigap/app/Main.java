package id.ac.sigap.app;

import id.ac.sigap.data.DataSeeder;
import id.ac.sigap.data.PoskoRepository;
import id.ac.sigap.model.Posko;
import id.ac.sigap.module1.AntreanService;
import id.ac.sigap.module1.KecamatanRegistry;
import id.ac.sigap.module2.BenchmarkService;
import id.ac.sigap.module2.SortSearchService;
import id.ac.sigap.module3.IndexService;
import id.ac.sigap.module4.PoskoGraph;
import id.ac.sigap.util.ConsoleInput;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

/** Satu-satunya titik masuk aplikasi SIGAP. */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        PrintStream out = new PrintStream(System.out, true, StandardCharsets.UTF_8);
        MenuController menu;
        try {
            PoskoRepository repository = DataSeeder.buatRepositorySeed();
            IndexService indexService = new IndexService(repository);
            KecamatanRegistry registry = new KecamatanRegistry();
            for (Posko posko : repository.getDaftarPosko()) {
                registry.daftarkan(posko.getKecamatan());
            }
            AntreanService antreanService = new AntreanService(repository, indexService, registry);
            menu = new MenuController(new ConsoleInput(System.in, out), out, repository, indexService,
                    antreanService, registry, new SortSearchService(), new BenchmarkService(),
                    new PoskoGraph());
        } catch (RuntimeException e) {
            out.println("SIGAP gagal dimulai: " + e.getMessage());
            System.exit(1);
            return;
        }
        menu.jalankan();
    }
}
