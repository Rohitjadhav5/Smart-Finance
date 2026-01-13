package com.finance.dsa.sorting;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * MergeSort implementation for stable sorting.
 * Demonstrates: Divide and conquer, stable sorting, merge operation
 * 
 * Time Complexity: O(n log n) always
 * Space Complexity: O(n) for auxiliary arrays
 */
public class MergeSort<T> {
    private final Comparator<T> comparator;
    private int comparisons = 0;
    private int merges = 0;

    public MergeSort(Comparator<T> comparator) {
        this.comparator = comparator;
    }

    /**
     * Sort a list using MergeSort algorithm (stable sort)
     */
    public List<T> sort(List<T> list) {
        if (list == null || list.size() <= 1) {
            return list;
        }
        comparisons = 0;
        merges = 0;
        return mergeSort(new ArrayList<>(list));
    }

    private List<T> mergeSort(List<T> list) {
        if (list.size() <= 1) {
            return list;
        }

        int mid = list.size() / 2;
        List<T> left = mergeSort(new ArrayList<>(list.subList(0, mid)));
        List<T> right = mergeSort(new ArrayList<>(list.subList(mid, list.size())));

        return merge(left, right);
    }

    private List<T> merge(List<T> left, List<T> right) {
        merges++;
        List<T> result = new ArrayList<>(left.size() + right.size());
        int i = 0, j = 0;

        while (i < left.size() && j < right.size()) {
            comparisons++;
            if (comparator.compare(left.get(i), right.get(j)) <= 0) {
                result.add(left.get(i++));
            } else {
                result.add(right.get(j++));
            }
        }

        // Add remaining elements
        while (i < left.size()) {
            result.add(left.get(i++));
        }
        while (j < right.size()) {
            result.add(right.get(j++));
        }

        return result;
    }

    /**
     * Sort in-place by replacing list contents
     */
    public void sortInPlace(List<T> list) {
        List<T> sorted = sort(list);
        list.clear();
        list.addAll(sorted);
    }

    public int getComparisons() {
        return comparisons;
    }

    public int getMerges() {
        return merges;
    }

    public String sortWithStats(List<T> list) {
        long startTime = System.nanoTime();
        List<T> sorted = sort(list);
        long endTime = System.nanoTime();
        double timeMs = (endTime - startTime) / 1_000_000.0;

        list.clear();
        list.addAll(sorted);

        return String.format("MergeSort: %d elements, %d comparisons, %d merges, %.3f ms",
                list.size(), comparisons, merges, timeMs);
    }
}
