package com.finance.dsa.datastructures;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Custom HashMap implementation using separate chaining.
 * Demonstrates: Hash table data structure, collision handling, dynamic resizing
 * 
 * Time Complexity: O(1) average for get/put, O(n) worst case
 * Space Complexity: O(n)
 */
public class CustomHashMap<K, V> {
    private static final int DEFAULT_CAPACITY = 16;
    private static final float LOAD_FACTOR = 0.75f;

    private List<Entry<K, V>>[] buckets;
    private int size;
    private int threshold;

    // Entry class for key-value pairs
    public static class Entry<K, V> {
        final K key;
        V value;

        Entry(K key, V value) {
            this.key = key;
            this.value = value;
        }

        public K getKey() {
            return key;
        }

        public V getValue() {
            return value;
        }

        @Override
        public String toString() {
            return key + "=" + value;
        }
    }

    @SuppressWarnings("unchecked")
    public CustomHashMap() {
        buckets = new ArrayList[DEFAULT_CAPACITY];
        size = 0;
        threshold = (int) (DEFAULT_CAPACITY * LOAD_FACTOR);
    }

    @SuppressWarnings("unchecked")
    public CustomHashMap(int initialCapacity) {
        int capacity = Math.max(1, initialCapacity);
        buckets = new ArrayList[capacity];
        size = 0;
        threshold = (int) (capacity * LOAD_FACTOR);
    }

    /**
     * Compute bucket index from key's hash
     */
    private int getBucketIndex(K key) {
        if (key == null) {
            return 0;
        }
        int hash = key.hashCode();
        // Spread bits and ensure positive index
        hash ^= (hash >>> 16);
        return Math.abs(hash % buckets.length);
    }

    /**
     * Put a key-value pair into the map
     * 
     * @return previous value or null
     */
    public V put(K key, V value) {
        int index = getBucketIndex(key);

        if (buckets[index] == null) {
            buckets[index] = new ArrayList<>();
        }

        // Check for existing key
        for (Entry<K, V> entry : buckets[index]) {
            if (Objects.equals(entry.key, key)) {
                V oldValue = entry.value;
                entry.value = value;
                return oldValue;
            }
        }

        // Add new entry
        buckets[index].add(new Entry<>(key, value));
        size++;

        // Resize if needed
        if (size > threshold) {
            resize();
        }

        return null;
    }

    /**
     * Get value by key
     * 
     * @return value or null if not found
     */
    public V get(K key) {
        int index = getBucketIndex(key);

        if (buckets[index] == null) {
            return null;
        }

        for (Entry<K, V> entry : buckets[index]) {
            if (Objects.equals(entry.key, key)) {
                return entry.value;
            }
        }

        return null;
    }

    /**
     * Get value or default if not found
     */
    public V getOrDefault(K key, V defaultValue) {
        V value = get(key);
        return value != null ? value : defaultValue;
    }

    /**
     * Check if key exists
     */
    public boolean containsKey(K key) {
        return get(key) != null;
    }

    /**
     * Remove entry by key
     * 
     * @return removed value or null
     */
    public V remove(K key) {
        int index = getBucketIndex(key);

        if (buckets[index] == null) {
            return null;
        }

        for (int i = 0; i < buckets[index].size(); i++) {
            Entry<K, V> entry = buckets[index].get(i);
            if (Objects.equals(entry.key, key)) {
                buckets[index].remove(i);
                size--;
                return entry.value;
            }
        }

        return null;
    }

    /**
     * Resize the bucket array when load factor exceeded
     */
    @SuppressWarnings("unchecked")
    private void resize() {
        List<Entry<K, V>>[] oldBuckets = buckets;
        int newCapacity = oldBuckets.length * 2;
        buckets = new ArrayList[newCapacity];
        threshold = (int) (newCapacity * LOAD_FACTOR);
        size = 0;

        // Rehash all entries
        for (List<Entry<K, V>> bucket : oldBuckets) {
            if (bucket != null) {
                for (Entry<K, V> entry : bucket) {
                    put(entry.key, entry.value);
                }
            }
        }
    }

    /**
     * Get all keys
     */
    public List<K> keys() {
        List<K> keyList = new ArrayList<>();
        for (List<Entry<K, V>> bucket : buckets) {
            if (bucket != null) {
                for (Entry<K, V> entry : bucket) {
                    keyList.add(entry.key);
                }
            }
        }
        return keyList;
    }

    /**
     * Get all values
     */
    public List<V> values() {
        List<V> valueList = new ArrayList<>();
        for (List<Entry<K, V>> bucket : buckets) {
            if (bucket != null) {
                for (Entry<K, V> entry : bucket) {
                    valueList.add(entry.value);
                }
            }
        }
        return valueList;
    }

    /**
     * Get all entries
     */
    public List<Entry<K, V>> entries() {
        List<Entry<K, V>> entryList = new ArrayList<>();
        for (List<Entry<K, V>> bucket : buckets) {
            if (bucket != null) {
                entryList.addAll(bucket);
            }
        }
        return entryList;
    }

    public int size() {
        return size;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public void clear() {
        for (int i = 0; i < buckets.length; i++) {
            buckets[i] = null;
        }
        size = 0;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("{");
        boolean first = true;
        for (Entry<K, V> entry : entries()) {
            if (!first) {
                sb.append(", ");
            }
            sb.append(entry.key).append("=").append(entry.value);
            first = false;
        }
        sb.append("}");
        return sb.toString();
    }
}
