package id.ac.sigap.structures;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class ManualStackTest {

    @Test
    void defaultCapacityIs100() {
        ManualStack<Integer> s = new ManualStack<>();
        assertEquals(100, s.capacity());
        assertTrue(s.isEmpty());
        assertFalse(s.isFull());
        assertEquals(0, s.size());
    }

    @Test
    void invalidCapacityRejected() {
        assertThrows(IllegalArgumentException.class, () -> new ManualStack<Integer>(0));
        assertThrows(IllegalArgumentException.class, () -> new ManualStack<Integer>(-1));
    }

    @Test
    void emptyPopAndPeekReturnNull() {
        ManualStack<String> s = new ManualStack<>(3);
        assertNull(s.pop());
        assertNull(s.peek());
        assertEquals(0, s.size());
    }

    @Test
    void pushNullRejected() {
        ManualStack<String> s = new ManualStack<>(3);
        assertThrows(IllegalArgumentException.class, () -> s.push(null));
        assertTrue(s.isEmpty());
    }

    @Test
    void lifoOrderPreserved() {
        ManualStack<Integer> s = new ManualStack<>(5);
        for (int i = 1; i <= 5; i++) {
            assertTrue(s.push(i));
        }
        for (int i = 5; i >= 1; i--) {
            assertEquals(i, s.pop());
        }
        assertTrue(s.isEmpty());
    }

    @Test
    void peekDoesNotRemove() {
        ManualStack<String> s = new ManualStack<>(3);
        s.push("A");
        s.push("B");
        assertEquals("B", s.peek());
        assertEquals("B", s.peek());
        assertEquals(2, s.size());
    }

    @Test
    void fullStackRejectsPushWithoutChangingState() {
        ManualStack<Integer> s = new ManualStack<>(3);
        assertTrue(s.push(1));
        assertTrue(s.push(2));
        assertTrue(s.push(3));
        assertTrue(s.isFull());
        assertFalse(s.push(4));
        assertEquals(3, s.size());
        assertEquals(3, s.peek());
    }

    @Test
    void stackReusableAfterOverflowAndPop() {
        ManualStack<Integer> s = new ManualStack<>(2);
        s.push(1);
        s.push(2);
        assertFalse(s.push(3));
        assertEquals(2, s.pop());
        assertFalse(s.isFull());
        assertTrue(s.push(9));
        assertEquals(9, s.pop());
        assertEquals(1, s.pop());
        assertNull(s.pop());
    }

    @Test
    void sizeTracksOperations() {
        ManualStack<Integer> s = new ManualStack<>(3);
        s.push(1);
        assertEquals(1, s.size());
        s.push(2);
        assertEquals(2, s.size());
        s.pop();
        assertEquals(1, s.size());
        s.pop();
        assertEquals(0, s.size());
        assertTrue(s.isEmpty());
    }

    @Test
    void temporaryStackCanReverseAndRestoreOrder() {
        // Pola yang dipakai untuk menghapus request dari tengah history (Phase 3).
        ManualStack<Integer> s = new ManualStack<>(5);
        s.push(1);
        s.push(2);
        s.push(3);
        ManualStack<Integer> temp = new ManualStack<>(5);
        while (!s.isEmpty()) {
            int v = s.pop();
            if (v != 1) {
                temp.push(v);
            }
        }
        while (!temp.isEmpty()) {
            s.push(temp.pop());
        }
        assertEquals(2, s.size());
        assertEquals(3, s.pop());
        assertEquals(2, s.pop());
    }
}
