
package structures;

import java.util.ArrayList;
public class CustomHashMap<K, V> {

    private class Node {
        K key;
        V value;
        Node next;

        Node(K key, V value) {
            this.key = key;
            this.value = value;
            this.next = null;
        }
    }

    private Node[] buckets;
    private int capacity;
    private int size;

    @SuppressWarnings("unchecked")
    public CustomHashMap() {
        capacity = 10;
        size = 0;
        buckets = (Node[]) new CustomHashMap.Node[capacity];
    }

    private int getIndex(K key) {
        return Math.abs(key.hashCode() % capacity);
    }

    // Insert or update a key-value pair
    public void put(K key, V value) {

        int index = getIndex(key);

        Node current = buckets[index];

        while (current != null) {

            if (current.key.equals(key)) {
                current.value = value;
                return;
            }

            current = current.next;
        }

        Node newNode = new Node(key, value);

        newNode.next = buckets[index];
        buckets[index] = newNode;

        size++;
    }

    // Retrieve value using key
    public V get(K key) {

        int index = getIndex(key);

        Node current = buckets[index];

        while (current != null) {

            if (current.key.equals(key)) {
                return current.value;
            }

            current = current.next;
        }

        return null;
    }

    // Check whether key exists
    public boolean containsKey(K key) {

        int index = getIndex(key);

        Node current = buckets[index];

        while (current != null) {

            if (current.key.equals(key)) {
                return true;
            }

            current = current.next;
        }

        return false;
    }

    public int size() {
        return size;
    }

    public ArrayList<K> getKeys() {

        ArrayList<K> keys = new ArrayList<>();

        for (int i = 0; i < capacity; i++) {

            Node current = buckets[i];

            while (current != null) {

                keys.add(current.key);
                current = current.next;
            }
        }

        return keys;
    }

}
