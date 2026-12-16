package edu.course.lab06;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class BoxTest {
    @Test
    void storesString() {
        Box<String> box = new Box<>("cat");
        assertEquals("cat", box.get());
        box.set("dog");
        assertEquals("dog", box.get());
        // box.set(123); // Does not compile: Box<String> accepts String.
    }

    @Test
    void storesInteger() {
        Box<Integer> box = new Box<>(10);
        assertEquals(Integer.valueOf(10), box.get());
        box.set(20);
        assertEquals(Integer.valueOf(20), box.get());
    }
}
