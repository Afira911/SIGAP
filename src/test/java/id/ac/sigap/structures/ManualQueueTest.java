package id.ac.sigap.structures;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

class ManualQueueTest {

    @Test
    void defaultCapacityIs100() {
        ManualQueue<Integer> q = new ManualQueue<>();
        assertEquals(100, q.capacity());
        assertTrue(q.isEmpty());
        assertFalse(q.isFull());
        assertEquals(0, q.size());
    }

    @Test
    void invalidCapacityRejected() {
        assertThrows(IllegalArgumentException.class, () -> new ManualQueue<Integer>(0));
        assertThrows(IllegalArgumentException.class, () -> new ManualQueue<Integer>(-5));
    }

    @Test
    void emptyDequeueAndPeekReturnNull() {
        ManualQueue<String> q = new ManualQueue<>(3);
        assertNull(q.dequeue());
        assertNull(q.peek());
        assertEquals(0, q.size());
    }

    @Test
    void enqueueNullRejected() {
        ManualQueue<String> q = new ManualQueue<>(3);
        assertThrows(IllegalArgumentException.class, () -> q.enqueue(null));
        assertTrue(q.isEmpty());
    }

    @Test
    void fifoOrderPreserved() {
        ManualQueue<Integer> q = new ManualQueue<>(5);
        for (int i = 1; i <= 5; i++) {
            assertTrue(q.enqueue(i));
        }
        for (int i = 1; i <= 5; i++) {
            assertEquals(i, q.dequeue());
        }
        assertTrue(q.isEmpty());
    }

    @Test
    void peekDoesNotRemove() {
        ManualQueue<String> q = new ManualQueue<>(3);
        q.enqueue("A");
        q.enqueue("B");
        assertEquals("A", q.peek());
        assertEquals("A", q.peek());
        assertEquals(2, q.size());
    }

    @Test
    void fullQueueRejectsEnqueueWithoutChangingState() {
        ManualQueue<Integer> q = new ManualQueue<>(3);
        assertTrue(q.enqueue(1));
        assertTrue(q.enqueue(2));
        assertTrue(q.enqueue(3));
        assertTrue(q.isFull());
        assertFalse(q.enqueue(4));
        assertEquals(3, q.size());
        assertEquals(1, q.peek());
        assertEquals(1, q.dequeue());
        assertEquals(2, q.dequeue());
        assertEquals(3, q.dequeue());
        assertNull(q.dequeue());
    }

    @Test
    void circularWrapAroundKeepsFifoOrder() {
        ManualQueue<Integer> q = new ManualQueue<>(3);
        q.enqueue(1);
        q.enqueue(2);
        q.enqueue(3);
        assertEquals(1, q.dequeue());
        assertEquals(2, q.dequeue());
        // rear kini wrap ke indeks awal
        assertTrue(q.enqueue(4));
        assertTrue(q.enqueue(5));
        assertTrue(q.isFull());
        assertFalse(q.enqueue(6));
        assertEquals(3, q.dequeue());
        assertEquals(4, q.dequeue());
        assertEquals(5, q.dequeue());
        assertTrue(q.isEmpty());
    }

    @Test
    void manyWrapAroundCyclesRemainConsistent() {
        // Kapasitas 4, tiap ronde masuk 3 dan keluar 3: front maju 3 (mod 4)
        // sehingga indeks berputar melewati batas array berkali-kali.
        ManualQueue<Integer> q = new ManualQueue<>(4);
        int nextIn = 0;
        int nextOut = 0;
        for (int round = 0; round < 50; round++) {
            for (int i = 0; i < 3; i++) {
                assertTrue(q.enqueue(nextIn++));
            }
            assertEquals(3, q.size());
            for (int i = 0; i < 3; i++) {
                assertEquals(nextOut++, q.dequeue());
            }
            assertTrue(q.isEmpty());
        }
        assertEquals(nextIn, nextOut);
    }

    @Test
    void reusableAfterBecomingEmpty() {
        ManualQueue<String> q = new ManualQueue<>(2);
        q.enqueue("A");
        q.dequeue();
        assertTrue(q.isEmpty());
        assertTrue(q.enqueue("B"));
        assertEquals("B", q.peek());
        assertEquals(1, q.size());
    }

    @Test
    void sizeTracksOperations() {
        ManualQueue<Integer> q = new ManualQueue<>(3);
        q.enqueue(1);
        assertEquals(1, q.size());
        q.enqueue(2);
        assertEquals(2, q.size());
        q.dequeue();
        assertEquals(1, q.size());
        q.dequeue();
        assertEquals(0, q.size());
    }
}
