package org.example;

import java.io.Serializable;
import java.util.Iterator;
import java.util.NoSuchElementException;

// Singly linked list, can be used in for-each loops
public class CustomLinkedList<T> implements Iterable<T>, Serializable {

    // One item in the list
    private static class Node<T> implements Serializable {
        private T data;
        private Node<T> next; // next node, or null at the end

        Node(T data) {
            this.data = data;
        }
    }

    private Node<T> head; // first node
    private Node<T> tail; // last node
    private int size;     // number of items

    // Add to the end
    public void add(T item) {
        Node<T> node = new Node<>(item);
        if (head == null) {
            head = node; // list was empty
        } else {
            tail.next = node;
        }
        tail = node;
        size++;
    }

    // Add to the front
    public void addFirst(T item) {
        Node<T> node = new Node<>(item);
        node.next = head;
        head = node;
        if (tail == null) {
            tail = node; // list was empty
        }
        size++;
    }

    // Insert at a position
    public void insertAt(int index, T item) {
        if (index < 0 || index > size) {
            throw new IndexOutOfBoundsException("Index " + index + " out of bounds for size " + size);
        }
        if (index == 0) {
            addFirst(item);
            return;
        }
        if (index == size) {
            add(item);
            return;
        }
        // Walk to the node before the position
        Node<T> previous = head;
        for (int i = 0; i < index - 1; i++) {
            previous = previous.next;
        }
        // Link the new node in after it
        Node<T> node = new Node<>(item);
        node.next = previous.next;
        previous.next = node;
        size++;
    }

    // Get item at a position
    public T get(int index) {
        checkIndex(index);
        Node<T> current = head;
        for (int i = 0; i < index; i++) {
            current = current.next;
        }
        return current.data;
    }

    // Replace item at a position
    public void set(int index, T item) {
        checkIndex(index);
        Node<T> current = head;
        for (int i = 0; i < index; i++) {
            current = current.next;
        }
        current.data = item;
    }

    // Remove item at a position and return it
    public T removeAt(int index) {
        checkIndex(index);
        Node<T> previous = null;
        Node<T> current = head;
        for (int i = 0; i < index; i++) {
            previous = current;
            current = current.next;
        }
        unlink(previous, current);
        return current.data;
    }

    // Remove first matching item, true if found
    public boolean remove(T item) {
        Node<T> previous = null;
        Node<T> current = head;
        while (current != null) {
            // Compare safely even if data is null
            if (current.data == null ? item == null : current.data.equals(item)) {
                unlink(previous, current);
                return true;
            }
            previous = current;
            current = current.next;
        }
        return false;
    }

    // True if item is in the list
    public boolean contains(T item) {
        return indexOf(item) != -1;
    }

    // Position of item, or -1 if not found
    public int indexOf(T item) {
        int index = 0;
        for (Node<T> current = head; current != null; current = current.next) {
            if (current.data == null ? item == null : current.data.equals(item)) {
                return index;
            }
            index++;
        }
        return -1;
    }

    public int size() {
        return size;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    // Empty the list
    public void clear() {
        head = null;
        tail = null;
        size = 0;
    }

    // Take a node out by linking around it
    private void unlink(Node<T> previous, Node<T> current) {
        if (previous == null) {
            head = current.next; // head first
        } else {
            previous.next = current.next; // skip over it
        }
        if (current == tail) {
            tail = previous; // tail last
        }
        size--;
    }

    // Throw if index is outside the list
    private void checkIndex(int index) {
        if (index < 0 || index >= size) {
            throw new IndexOutOfBoundsException("Index " + index + " out of bounds for size " + size);
        }
    }

    // Lets the list be used in for-each loops
    @Override
    public Iterator<T> iterator() {
        return new Iterator<T>() {
            private Node<T> current = head;

            @Override
            public boolean hasNext() {
                return current != null;
            }

            // Return current item and move on
            @Override
            public T next() {
                if (current == null) {
                    throw new NoSuchElementException();
                }
                T data = current.data;
                current = current.next;
                return data;
            }
        };
    }

    // Print as [a, b, c]
    @Override
    public String toString() {
        StringBuilder builder = new StringBuilder("[");
        for (Node<T> current = head; current != null; current = current.next) {
            builder.append(current.data);
            if (current.next != null) {
                builder.append(", ");
            }
        }
        return builder.append("]").toString();
    }
}
