package org.example;

import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;

// Tests for the custom hash table (separate chaining)
public class HashTableTest {

    private HashTable<String> table;

    @Before
    public void setUp() {
        table = new HashTable<>();
    }

    @Test
    public void newTableIsEmpty() {
        assertTrue(table.isEmpty());
        assertEquals(0, table.size());
        assertEquals(11, table.capacity());
        assertNull(table.get("missing"));
    }

    @Test
    public void putAndGet() {
        table.put("LOT1", "Chair");
        table.put("LOT2", "Vase");
        assertEquals("Chair", table.get("LOT1"));
        assertEquals("Vase", table.get("LOT2"));
        assertEquals(2, table.size());
        assertFalse(table.isEmpty());
    }

    @Test
    public void putSameKeyReplacesValue() {
        table.put("LOT1", "Chair");
        table.put("LOT1", "Table");
        assertEquals("Table", table.get("LOT1"));
        assertEquals(1, table.size());
    }

    @Test
    public void containsKey() {
        table.put("LOT1", "Chair");
        assertTrue(table.containsKey("LOT1"));
        assertFalse(table.containsKey("LOT2"));
    }

    @Test
    public void hashIsAlwaysAValidIndex() {
        String[] keys = {"", "a", "LOT1", "BIDDER99", "a very long key with lots of characters in it"};
        for (String key : keys) {
            int h = table.hash(key);
            assertTrue(h >= 0 && h < table.capacity());
        }
    }

    @Test
    public void collidingKeysAreAllKept() {
        // A tiny table forces keys to share buckets and resize several times
        HashTable<Integer> tiny = new HashTable<>(1);
        tiny.put("A", 1);
        tiny.put("B", 2);
        tiny.put("C", 3);
        assertEquals(Integer.valueOf(1), tiny.get("A"));
        assertEquals(Integer.valueOf(2), tiny.get("B"));
        assertEquals(Integer.valueOf(3), tiny.get("C"));
    }

    @Test
    public void removeFromChainHeadMiddleAndEnd() {
        HashTable<Integer> chained = new HashTable<>(1000);
        // Find three keys in the same bucket so they form one chain
        String[] sameBucket = new String[3];
        int found = 0;
        int target = chained.hash("K0");
        for (int i = 0; found < 3; i++) {
            String key = "K" + i;
            if (chained.hash(key) == target) {
                sameBucket[found++] = key;
            }
        }
        for (int i = 0; i < 3; i++) {
            chained.put(sameBucket[i], i);
        }

        assertEquals(Integer.valueOf(1), chained.remove(sameBucket[1]));
        assertNull(chained.get(sameBucket[1]));
        assertEquals(Integer.valueOf(0), chained.get(sameBucket[0]));
        assertEquals(Integer.valueOf(2), chained.get(sameBucket[2]));

        assertEquals(Integer.valueOf(2), chained.remove(sameBucket[2]));
        assertEquals(Integer.valueOf(0), chained.remove(sameBucket[0]));
        assertTrue(chained.isEmpty());
    }

    @Test
    public void removeMissingKeyReturnsNull() {
        table.put("LOT1", "Chair");
        assertNull(table.remove("LOT2"));
        assertEquals(1, table.size());
    }

    @Test
    public void removeReturnsValueAndShrinksSize() {
        table.put("LOT1", "Chair");
        table.put("LOT2", "Vase");
        assertEquals("Chair", table.remove("LOT1"));
        assertNull(table.get("LOT1"));
        assertEquals(1, table.size());
    }

    @Test
    public void resizesWhenLoadFactorPassed() {
        // 11 * 0.75 = 8.25, so the 9th item should make it grow to 23
        for (int i = 1; i <= 8; i++) {
            table.put("KEY" + i, "V" + i);
        }
        assertEquals(11, table.capacity());
        table.put("KEY9", "V9");
        assertEquals(23, table.capacity());
        assertEquals(9, table.size());
    }

    @Test
    public void everythingCanStillBeFoundAfterManyResizes() {
        for (int i = 0; i < 500; i++) {
            table.put("LOT" + i, "Value" + i);
        }
        assertEquals(500, table.size());
        for (int i = 0; i < 500; i++) {
            assertEquals("Value" + i, table.get("LOT" + i));
        }
    }

    @Test
    public void valuesReturnsEveryValue() {
        table.put("A", "1");
        table.put("B", "2");
        table.put("C", "3");
        CustomLinkedList<String> values = table.values();
        assertEquals(3, values.size());
        assertTrue(values.contains("1"));
        assertTrue(values.contains("2"));
        assertTrue(values.contains("3"));
    }

    @Test
    public void valuesOfEmptyTableIsEmpty() {
        assertTrue(table.values().isEmpty());
    }
}
