package id.ac.sigap.structures;

/**
 * Queue FIFO manual berbasis circular array berkapasitas tetap.
 *
 * Invariant:
 * - front : indeks elemen terdepan (yang akan di-dequeue).
 * - rear  : indeks slot kosong berikutnya untuk enqueue.
 * - size  : jumlah elemen saat ini (0..capacity).
 *
 * Perilaku kondisi batas (terdokumentasi):
 * - enqueue pada queue penuh mengembalikan false tanpa mengubah state.
 * - dequeue/peek pada queue kosong mengembalikan null.
 * - enqueue(null) melempar IllegalArgumentException, sehingga null
 *   selalu berarti "queue kosong" pada dequeue/peek.
 */
public class ManualQueue<T> {

    public static final int DEFAULT_CAPACITY = 100;

    private final Object[] data;
    private int front;
    private int rear;
    private int size;

    public ManualQueue() {
        this(DEFAULT_CAPACITY);
    }

    public ManualQueue(int capacity) {
        if (capacity <= 0) {
            throw new IllegalArgumentException("Kapasitas harus lebih dari 0.");
        }
        this.data = new Object[capacity];
        this.front = 0;
        this.rear = 0;
        this.size = 0;
    }

    /** Menambah elemen di belakang. Mengembalikan false jika queue penuh. */
    public boolean enqueue(T item) {
        if (item == null) {
            throw new IllegalArgumentException("Item tidak boleh null.");
        }
        if (isFull()) {
            return false;
        }
        data[rear] = item;
        rear = (rear + 1) % data.length;
        size++;
        return true;
    }

    /** Mengambil elemen terdepan. Mengembalikan null jika queue kosong. */
    @SuppressWarnings("unchecked")
    public T dequeue() {
        if (isEmpty()) {
            return null;
        }
        T item = (T) data[front];
        data[front] = null;
        front = (front + 1) % data.length;
        size--;
        return item;
    }

    /** Melihat elemen terdepan tanpa menghapus. Null jika queue kosong. */
    @SuppressWarnings("unchecked")
    public T peek() {
        if (isEmpty()) {
            return null;
        }
        return (T) data[front];
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public boolean isFull() {
        return size == data.length;
    }

    public int size() {
        return size;
    }

    public int capacity() {
        return data.length;
    }
}
