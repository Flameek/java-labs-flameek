package edu.course.lab06;

import java.util.NoSuchElementException;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class StackTest {
    @Test
    void startsEmpty() {
        Stack<String> stack = new Stack<>();
        assertTrue(stack.isEmpty());
        assertEquals(0, stack.size());
    }

    @Test
    void pushUpdatesSize() {
        Stack<Integer> stack = new Stack<>();
        stack.push(10);
        stack.push(20);
        assertFalse(stack.isEmpty());
        assertEquals(2, stack.size());
    }

    @Test
    void peekDoesNotRemove() {
        Stack<String> stack = new Stack<>();
        stack.push("first");
        stack.push("last");
        assertEquals("last", stack.peek());
        assertEquals(2, stack.size());
    }

    @Test
    void popFollowsLifo() {
        Stack<Integer> stack = new Stack<>();
        stack.push(10);
        stack.push(20);
        stack.push(30);
        assertEquals(Integer.valueOf(30), stack.pop());
        assertEquals(Integer.valueOf(20), stack.pop());
        assertEquals(Integer.valueOf(10), stack.pop());
        assertTrue(stack.isEmpty());
    }

    @Test
    void worksWithStrings() {
        Stack<String> stack = new Stack<>();
        stack.push("cat");
        stack.push("dog");
        assertEquals("dog", stack.pop());
        assertEquals("cat", stack.peek());
    }

    @Test
    void rejectsNull() {
        Stack<String> stack = new Stack<>();
        assertThrows(IllegalArgumentException.class, () -> stack.push(null));
        assertTrue(stack.isEmpty());
    }

    @Test
    void emptyPopThrows() {
        Stack<Integer> stack = new Stack<>();
        assertThrows(NoSuchElementException.class, stack::pop);
    }

    @Test
    void emptyPeekThrows() {
        Stack<Integer> stack = new Stack<>();
        assertThrows(NoSuchElementException.class, stack::peek);
    }
}
