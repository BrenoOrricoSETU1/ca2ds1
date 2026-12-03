package org.example;

import java.io.Serializable;

// Hash table with String keys, using separate chaining
public class HashTable<V> implements Serializable {

    // One entry in a bucket's chain
    private static class HashNode<V> implements Serializable {
        String key;
        V value;
        HashNode<V> next; // next node in the same bucket

        HashNode(String key, V value) {
            this.key = key;
            this.value = value;
        }
    }

    private HashNode<V>[] table; // the buckets
    private int size;            // number of items stored

    // Default size of 11 buckets
    public HashTable() {
        this(11);
    }

    @SuppressWarnings("unchecked")
    public HashTable(int capacity) {
        table = new HashNode[capacity];
        size = 0;
    }

    // Turn a key into a bucket index
    public int hash(String key) {
        int hash = 0;
        for (int i = 0; i < key.length(); i++) {
            // Mod each step keeps the number in range
            hash = (hash * 31 + key.charAt(i)) % table.length;
        }
        return hash;
    }

    // Add or update a value
    public void put(String key, V value) {
        int index = hash(key);
        HashNode<V> current = table[index];

        // If key exists, update its value
        while (current != null) {
            if (current.key.equals(key)) {
                current.value = value;
                return;
            }
            current = current.next;
        }

        // Otherwise add new node at front of chain
        HashNode<V> newNode = new HashNode<>(key, value);
        newNode.next = table[index];
        table[index] = newNode;
        size++;

        // Grow if over 75% full
        if (size > table.length * 0.75) {
            resize();
        }
    }

    // Find a value by key, or null
    public V get(String key) {
        int index = hash(key);
        HashNode<V> current = table[index];

        // Walk the chain looking for the key
        while (current != null) {
            if (current.key.equals(key)) {
                return current.value;
            }
            current = current.next;
        }
        return null;
    }

    // True if key is stored
    public boolean containsKey(String key) {
        return get(key) != null;
    }

    // Remove a key and return its value, or null
    public V remove(String key) {
        int index = hash(key);
        HashNode<V> current = table[index];
        HashNode<V> previous = null;

        while (current != null) {
            if (current.key.equals(key)) {
                // Unlink the node from the chain
                if (previous == null) {
                    table[index] = current.next; // was first in chain
                } else {
                    previous.next = current.next; // skip over it
                }
                size--;
                return current.value;
            }
            previous = current;
            current = current.next;
        }
        return null;
    }

    // All values in one list
    public CustomLinkedList<V> values() {
        CustomLinkedList<V> list = new CustomLinkedList<>();
        // Go through every bucket and every chain
        for (int i = 0; i < table.length; i++) {
            HashNode<V> current = table[i];
            while (current != null) {
                list.add(current.value);
                current = current.next;
            }
        }
        return list;
    }

    public int size() {
        return size;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    // Number of buckets
    public int capacity() {
        return table.length;
    }

    // Make table about twice as big and re adds everything
    @SuppressWarnings("unchecked")
    private void resize() {
        HashNode<V>[] oldTable = table;
        table = new HashNode[oldTable.length * 2 + 1]; // keep size odd
        size = 0;

        // Keys hash differently now, so put them all back in
        for (int i = 0; i < oldTable.length; i++) {
            HashNode<V> current = oldTable[i];
            while (current != null) {
                put(current.key, current.value);
                current = current.next;
            }
        }
    }

    // Print each bucket and its chain (for testing)
    public void displayTable() {
        for (int i = 0; i < table.length; i++) {
            System.out.print(i + ": ");
            HashNode<V> current = table[i];
            while (current != null) {
                System.out.print(current.key + " -> ");
                current = current.next;
            }
            System.out.println("null");
        }
    }
}
