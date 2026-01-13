package com.finance.dsa.datastructures;

import com.finance.model.Transaction;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.NoSuchElementException;

/**
 * Priority Queue implementation using Min-Heap for transactions.
 * Demonstrates: Heap data structure, priority queue, array-based tree
 * 
 * Time Complexity: O(log n) for insert/extract, O(1) for peek
 * Space Complexity: O(n)
 */
public class TransactionPriorityQueue {
    private final List<Transaction> heap;
    private final Comparator<Transaction> comparator;

    /**
     * Create priority queue with custom comparator
     */
    public TransactionPriorityQueue(Comparator<Transaction> comparator) {
        this.heap = new ArrayList<>();
        this.comparator = comparator;
    }

    /**
     * Create priority queue ordered by date (most recent first)
     */
    public TransactionPriorityQueue() {
        this(Comparator.comparing(Transaction::getTransactionDate).reversed());
    }

    /**
     * Create priority queue ordered by amount (highest first)
     */
    public static TransactionPriorityQueue byAmountDescending() {
        return new TransactionPriorityQueue(
                Comparator.comparing(Transaction::getAmount).reversed());
    }

    /**
     * Create priority queue ordered by amount (lowest first)
     */
    public static TransactionPriorityQueue byAmountAscending() {
        return new TransactionPriorityQueue(
                Comparator.comparing(Transaction::getAmount));
    }

    /**
     * Insert transaction into the queue
     */
    public void insert(Transaction transaction) {
        heap.add(transaction);
        heapifyUp(heap.size() - 1);
    }

    /**
     * Get and remove highest priority transaction
     */
    public Transaction extract() {
        if (isEmpty()) {
            throw new NoSuchElementException("Priority queue is empty");
        }

        Transaction result = heap.get(0);
        Transaction last = heap.remove(heap.size() - 1);

        if (!isEmpty()) {
            heap.set(0, last);
            heapifyDown(0);
        }

        return result;
    }

    /**
     * Peek at highest priority transaction without removing
     */
    public Transaction peek() {
        if (isEmpty()) {
            throw new NoSuchElementException("Priority queue is empty");
        }
        return heap.get(0);
    }

    /**
     * Restore heap property upward after insertion
     */
    private void heapifyUp(int index) {
        while (index > 0) {
            int parentIndex = (index - 1) / 2;
            if (comparator.compare(heap.get(index), heap.get(parentIndex)) < 0) {
                swap(index, parentIndex);
                index = parentIndex;
            } else {
                break;
            }
        }
    }

    /**
     * Restore heap property downward after extraction
     */
    private void heapifyDown(int index) {
        int size = heap.size();
        while (true) {
            int leftChild = 2 * index + 1;
            int rightChild = 2 * index + 2;
            int smallest = index;

            if (leftChild < size && comparator.compare(heap.get(leftChild), heap.get(smallest)) < 0) {
                smallest = leftChild;
            }

            if (rightChild < size && comparator.compare(heap.get(rightChild), heap.get(smallest)) < 0) {
                smallest = rightChild;
            }

            if (smallest != index) {
                swap(index, smallest);
                index = smallest;
            } else {
                break;
            }
        }
    }

    private void swap(int i, int j) {
        Transaction temp = heap.get(i);
        heap.set(i, heap.get(j));
        heap.set(j, temp);
    }

    /**
     * Get the top N transactions
     */
    public List<Transaction> getTopN(int n) {
        List<Transaction> result = new ArrayList<>();
        TransactionPriorityQueue copy = new TransactionPriorityQueue(comparator);

        // Copy all transactions
        for (Transaction t : heap) {
            copy.insert(t);
        }

        // Extract top N
        for (int i = 0; i < n && !copy.isEmpty(); i++) {
            result.add(copy.extract());
        }

        return result;
    }

    /**
     * Add all transactions from a list
     */
    public void addAll(List<Transaction> transactions) {
        for (Transaction t : transactions) {
            insert(t);
        }
    }

    /**
     * Extract all elements in priority order
     */
    public List<Transaction> extractAll() {
        List<Transaction> result = new ArrayList<>();
        while (!isEmpty()) {
            result.add(extract());
        }
        return result;
    }

    public int size() {
        return heap.size();
    }

    public boolean isEmpty() {
        return heap.isEmpty();
    }

    public void clear() {
        heap.clear();
    }

    @Override
    public String toString() {
        return "PriorityQueue{size=" + size() + ", top=" + (isEmpty() ? "empty" : peek()) + "}";
    }
}
