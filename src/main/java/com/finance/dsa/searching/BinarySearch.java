package com.finance.dsa.searching;

import java.util.Comparator;
import java.util.List;

/**
 * Binary Search implementation for efficient lookups.
 * Demonstrates: Binary search algorithm, generics, search variations
 * 
 * Time Complexity: O(log n)
 * Space Complexity: O(1) iterative / O(log n) recursive
 */
public class BinarySearch<T> {
    private final Comparator<T> comparator;

    public BinarySearch(Comparator<T> comparator) {
        this.comparator = comparator;
    }

    /**
     * Find exact element in sorted list
     * 
     * @return index of element or -1 if not found
     */
    public int search(List<T> sortedList, T target) {
        if (sortedList == null || sortedList.isEmpty()) {
            return -1;
        }
        return binarySearch(sortedList, target, 0, sortedList.size() - 1);
    }

    private int binarySearch(List<T> list, T target, int low, int high) {
        while (low <= high) {
            int mid = low + (high - low) / 2;
            int cmp = comparator.compare(list.get(mid), target);

            if (cmp == 0) {
                return mid;
            } else if (cmp < 0) {
                low = mid + 1;
            } else {
                high = mid - 1;
            }
        }
        return -1;
    }

    /**
     * Find the index where element should be inserted to maintain sorted order
     * 
     * @return insertion point index
     */
    public int findInsertionPoint(List<T> sortedList, T target) {
        if (sortedList == null || sortedList.isEmpty()) {
            return 0;
        }

        int low = 0;
        int high = sortedList.size();

        while (low < high) {
            int mid = low + (high - low) / 2;
            if (comparator.compare(sortedList.get(mid), target) < 0) {
                low = mid + 1;
            } else {
                high = mid;
            }
        }
        return low;
    }

    /**
     * Find the first occurrence of element (for duplicates)
     * 
     * @return index of first occurrence or -1 if not found
     */
    public int findFirst(List<T> sortedList, T target) {
        int index = findInsertionPoint(sortedList, target);
        if (index < sortedList.size() && comparator.compare(sortedList.get(index), target) == 0) {
            return index;
        }
        return -1;
    }

    /**
     * Find the last occurrence of element (for duplicates)
     * 
     * @return index of last occurrence or -1 if not found
     */
    public int findLast(List<T> sortedList, T target) {
        if (sortedList == null || sortedList.isEmpty()) {
            return -1;
        }

        int low = 0;
        int high = sortedList.size() - 1;
        int result = -1;

        while (low <= high) {
            int mid = low + (high - low) / 2;
            int cmp = comparator.compare(sortedList.get(mid), target);

            if (cmp == 0) {
                result = mid;
                low = mid + 1; // Continue searching right
            } else if (cmp < 0) {
                low = mid + 1;
            } else {
                high = mid - 1;
            }
        }
        return result;
    }

    /**
     * Find elements in range [start, end] inclusive
     * 
     * @return array of [startIndex, endIndex] or [-1, -1] if none found
     */
    public int[] findRange(List<T> sortedList, T start, T end) {
        int startIdx = findInsertionPoint(sortedList, start);

        // Find first element > end
        int endIdx = startIdx;
        while (endIdx < sortedList.size() && comparator.compare(sortedList.get(endIdx), end) <= 0) {
            endIdx++;
        }

        if (startIdx >= sortedList.size() || startIdx == endIdx) {
            return new int[] { -1, -1 };
        }

        return new int[] { startIdx, endIdx - 1 };
    }

    /**
     * Count occurrences of element
     */
    public int count(List<T> sortedList, T target) {
        int first = findFirst(sortedList, target);
        if (first == -1) {
            return 0;
        }
        int last = findLast(sortedList, target);
        return last - first + 1;
    }
}
