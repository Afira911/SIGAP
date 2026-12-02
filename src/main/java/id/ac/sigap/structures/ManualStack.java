package id.ac.sigap.structures;

/**
 * Stack LIFO manual berbasis array berkapasitas tetap.
 *
 * Invariant:
 * - top = -1 berarti stack kosong.
 * - top = indeks elemen teratas; size = top + 1.
 *
 * Perilaku kondisi batas (terdokumentasi):
 * - push pada stack penuh mengembalikan false tanpa mengubah state.
 * - pop/peek pada stack kosong mengembalikan null.
 * - push(null) melempar IllegalArgumentException, sehingga null
 *   selalu berarti "stack kosong" pada pop/peek.
 */
public class ManualStack<T> {

    public static final int DEFAULT_CAPACITY = 100;
    private static final int EMPTY_TOP = -1;

    private final Object[] data;
    private int top;

    public ManualStack() {
        this(DEFAULT_CAPACITY);
    }

    public ManualStack(int capacity) {
        if (capacity <= 0) {
            throw new IllegalArgumentException("Kapasitas harus lebih dari 0.");
        }
        this.data = new Object[capacity];
        this.top = EMPTY_TOP;
    }

    /** Menambah elemen di puncak. Mengembalikan false jika stack penuh. */
    public boolean push(T item) {
        if (item == null) {
            throw new IllegalArgumentException("Item tidak boleh null.");
        }
        if (isFull()) {
            return false;
        }
        top++;
        data[top] = item;
        return true;
    }

    /** Mengambil elemen teratas. Mengembalikan null jika stack kosong. */
    @SuppressWarnings("unchecked")
    public T pop() {
        if (isEmpty()) {
            return null;
        }
        T item = (T) data[top];
        data[top] = null;
        top--;
        return item;
    }

    /** Melihat elemen teratas tanpa menghapus. Null jika stack kosong. */
    @SuppressWarnings("unchecked")
    public T peek() {
        if (isEmpty()) {
            return null;
        }
        return (T) data[top];
    }

    public boolean isEmpty() {
        return top == EMPTY_TOP;
    }

    public boolean isFull() {
        return top == data.length - 1;
    }

    public int size() {
        return top + 1;
    }

    public int capacity() {
        return data.length;
    }
}
