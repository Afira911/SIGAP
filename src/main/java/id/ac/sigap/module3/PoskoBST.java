package id.ac.sigap.module3;

import id.ac.sigap.model.Posko;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/** Indeks stok; bangun ulang setelah stok objek master berubah. */
public class PoskoBST {
    private static class Node {
        private Posko posko;
        private Node kiri;
        private Node kanan;

        private Node(Posko posko) {
            this.posko = posko;
        }
    }

    private Node root;

    public void insertBST(Posko posko) {
        root = insert(root, Objects.requireNonNull(posko));
    }

    private Node insert(Node node, Posko posko) {
        if (node == null) {
            return new Node(posko);
        }
        int hasil = bandingkan(posko, node.posko);
        if (hasil < 0) {
            node.kiri = insert(node.kiri, posko);
        } else if (hasil > 0) {
            node.kanan = insert(node.kanan, posko);
        } else {
            node.posko = posko; // Kunci identik tidak membuat node duplikat.
        }
        return node;
    }

    private int bandingkan(Posko a, Posko b) {
        // Stok -0.0 dan 0.0 dianggap sama secara numerik.
        if (a.getStokLogistik() < b.getStokLogistik()) {
            return -1;
        }
        if (a.getStokLogistik() > b.getStokLogistik()) {
            return 1;
        }
        return a.getKodePosko().compareTo(b.getKodePosko());
    }

    public List<Posko> tampilInOrderBST() {
        List<Posko> hasil = new ArrayList<>();
        inOrder(root, hasil);
        return hasil;
    }

    private void inOrder(Node node, List<Posko> hasil) {
        if (node == null) {
            return;
        }
        inOrder(node.kiri, hasil);
        hasil.add(node.posko);
        inOrder(node.kanan, hasil);
    }

    public Optional<Posko> cariPoskoStokMinimum() {
        if (root == null) {
            return Optional.empty();
        }
        Node node = root;
        while (node.kiri != null) {
            node = node.kiri;
        }
        return Optional.of(node.posko);
    }

    public void kosongkan() {
        root = null;
    }
}
