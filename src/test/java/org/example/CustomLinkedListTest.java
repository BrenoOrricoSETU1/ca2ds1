package org.example;

import org.junit.Before;
import org.junit.Test;

import java.util.Iterator;
import java.util.NoSuchElementException;

import static org.junit.Assert.*;

// Tests for the custom linked list used throughout the system
public class CustomLinkedListTest {

    private CustomLinkedList<String> list;

    @Before
    public void setUp() {
        list = new CustomLinkedList<>();
    }

    // Fills the list with A, B, C
    private void addABC() {
        list.add("A");
        list.add("B");
        list.add("C");
    }

    @Test
    public void newListIsEmpty() {
        assertTrue(list.isEmpty());
        assertEquals(0, list.size());
        assertEquals("[]", list.toString());
    }

    @Test
    public void addPutsItemsAtTheEnd() {
        addABC();
        assertEquals(3, list.size());
        assertFalse(list.isEmpty());
        assertEquals("A", list.get(0));
        assertEquals("C", list.get(2));
        assertEquals("[A, B, C]", list.toString());
    }

    @Test
    public void addFirstPutsItemAtTheStart() {
        list.addFirst("B");
        list.addFirst("A");
        list.add("C"); // tail must still be correct after addFirst on an empty list
        assertEquals("[A, B, C]", list.toString());
    }

    @Test
    public void insertAtStartMiddleAndEnd() {
        list.add("B");
        list.insertAt(0, "A");
        list.insertAt(2, "D");
        list.insertAt(2, "C");
        assertEquals("[A, B, C, D]", list.toString());
        assertEquals(4, list.size());
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void insertAtPastEndThrows() {
        list.add("A");
        list.insertAt(2, "B");
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void insertAtNegativeThrows() {
        list.insertAt(-1, "A");
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void getOnEmptyListThrows() {
        list.get(0);
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void getPastEndThrows() {
        addABC();
        list.get(3);
    }

    @Test
    public void setReplacesItem() {
        addABC();
        list.set(1, "X");
        assertEquals("[A, X, C]", list.toString());
        assertEquals(3, list.size());
    }

    @Test
    public void removeAtHeadMiddleAndTail() {
        addABC();
        list.add("D");
        assertEquals("A", list.removeAt(0));
        assertEquals("C", list.removeAt(1));
        assertEquals("D", list.removeAt(1));
        assertEquals("[B]", list.toString());

        // tail was removed, so adding again must still work
        list.add("E");
        assertEquals("[B, E]", list.toString());
    }

    @Test
    public void removeByValue() {
        addABC();
        assertTrue(list.remove("B"));
        assertFalse(list.remove("Z"));
        assertEquals("[A, C]", list.toString());
        assertEquals(2, list.size());
    }

    @Test
    public void removingLastItemThenAddingWorks() {
        list.add("A");
        assertTrue(list.remove("A"));
        assertTrue(list.isEmpty());
        list.add("B");
        assertEquals("[B]", list.toString());
    }

    @Test
    public void removeOnlyRemovesFirstMatch() {
        list.add("A");
        list.add("B");
        list.add("A");
        assertTrue(list.remove("A"));
        assertEquals("[B, A]", list.toString());
    }

    @Test
    public void handlesNullItems() {
        list.add(null);
        list.add("A");
        assertTrue(list.contains(null));
        assertEquals(0, list.indexOf(null));
        assertTrue(list.remove(null));
        assertEquals("[A]", list.toString());
    }

    @Test
    public void containsAndIndexOf() {
        addABC();
        assertTrue(list.contains("B"));
        assertFalse(list.contains("Z"));
        assertEquals(2, list.indexOf("C"));
        assertEquals(-1, list.indexOf("Z"));
    }

    @Test
    public void clearEmptiesTheList() {
        addABC();
        list.clear();
        assertTrue(list.isEmpty());
        list.add("X");
        assertEquals("[X]", list.toString());
    }

    @Test
    public void iteratorVisitsItemsInOrder() {
        addABC();
        StringBuilder visited = new StringBuilder();
        for (String s : list) {
            visited.append(s);
        }
        assertEquals("ABC", visited.toString());
    }

    @Test(expected = NoSuchElementException.class)
    public void iteratorThrowsWhenFinished() {
        list.add("A");
        Iterator<String> it = list.iterator();
        it.next();
        assertFalse(it.hasNext());
        it.next();
    }
}
