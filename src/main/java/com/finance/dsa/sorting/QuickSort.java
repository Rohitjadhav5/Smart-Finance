package com.finance.dsa.sorting;

import java.util.Comparator;
import java.util.List;

/**
 * QuickSort implementation for sorting transactions.
 * Demonstrates: Divide and conquer algorithm, generics, comparator usage
 * 
 * Time Complexity: O(n log n) average, O(n²) worst case
 * Space Complexity: O(log n) for recursion stack
 */
public class QuickSort<T> {
    private final Comparator<T> comparator;
    private int comparisons = 0;
    private int swaps = 0;

    public QuickSort(Comparator<T> comparator) {
        this.comparator = comparator;
    }

    /**
     * Sort a list using QuickSort algorithm
     */
    public void sort(List<T> list) {
        if (list == null || list.size() <= 1) {
            return;
        }
        comparisons = 0;
        swaps = 0;
        quickSort(list, 0, list.size() - 1);
    }

    private void quickSort(List<T> list, int low, int high) {
        if (low < high) {
            int pivotIndex = partition(list, low, high);
            quickSort(list, low, pivotIndex - 1);
            quickSort(list, pivotIndex + 1, high);
        }
    }

    private int partition(List<T> list, int low, int high) {
        // Choose middle element as pivot (better for sorted arrays)
        int mid = low + (high - low) / 2;
        swap(list, mid, high);

        T pivot = list.get(high);
        int i = low - 1;

        for (int j = low; j < high; j++) {
            comparisons++;
            if (comparator.compare(list.get(j), pivot) <= 0) {
                i++;
                swap(list, i, j);
            }
        }
        swap(list, i + 1, high);
        return i + 1;
    }

    private void swap(List<T> list, int i, int j) {
        if (i != j) {
            T temp = list.get(i);
            list.set(i, list.get(j));
            list.set(j, temp);
            swaps++;
        }
    }

    /**
     * Get the number of comparisons made in last sort
     */
    public int getComparisons() {
        return comparisons;
    }

    /**
     * Get the number of swaps made in last sort
     */
    public int getSwaps() {
        return swaps;
    }

    /**
     * Sort and return statistics
     */
    public String sortWithStats(List<T> list) {
        long startTime = System.nanoTime();
        sort(list);
        long endTime = System.nanoTime();
        double timeMs = (endTime - startTime) / 1_000_000.0;

        return String.format("QuickSort: %d elements, %d comparisons, %d swaps, %.3f ms",
                list.size(), comparisons, swaps, timeMs);
    }
}
