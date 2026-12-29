/*
 * Problem : Merge sort — sort an array by splitting it in half, sorting each half,
 *           and merging the two sorted halves back together
 * CP      : https://cp-algorithms.com/sequences/inversions.html
 *
 * Why merge sort rather than a quadratic sort:
 * Splitting halves the array, and merging two sorted halves is one linear pass. That
 * gives O(n log n) instead of O(n^2), which is the difference between a second and a
 * minute on a million numbers.
 *
 * Why it counts inversions for free:
 * An inversion is a pair i < j with a[i] > a[j]. While merging, every time an element
 * is taken from the right half, it is smaller than everything left in the left half,
 * so it forms an inversion with each of those. Adding that count at that moment gives
 * the total without a second pass.
 *
 * Approach:
 * 1. Split the array into a left and a right half.
 * 2. Sort each half by the same function.
 * 3. Merge: take the smaller head of the two halves; when the right head wins, add
 *    the number of remaining left elements to the inversion count.
 *
 * Time : O(n log n) | Space : O(n) for the merge buffer
 */

import java.util.*;

public class mergeSort {

    static long inversions;

    static int[] sort(int[] input) {
        inversions = 0;
        int[] work = input.clone();
        int[] buffer = new int[input.length];
        sortRange(work, buffer, 0, work.length);
        return work;
    }

    static void sortRange(int[] a, int[] buffer, int from, int to) {
        if (to - from < 2) return;
        int mid = (from + to) >>> 1;
        sortRange(a, buffer, from, mid);
        sortRange(a, buffer, mid, to);
        merge(a, buffer, from, mid, to);
    }

    static void merge(int[] a, int[] buffer, int from, int mid, int to) {
        int i = from, j = mid, k = from;
        while (i < mid && j < to) {
            if (a[i] <= a[j]) {
                buffer[k++] = a[i++];
            } else {
                // Everything still waiting in the left half is bigger than a[j].
                inversions += mid - i;
                buffer[k++] = a[j++];
            }
        }
        while (i < mid) buffer[k++] = a[i++];
        while (j < to) buffer[k++] = a[j++];
        System.arraycopy(buffer, from, a, from, to - from);
    }

    // Straightforward O(n^2) count, used only to check the fast one.
    static long countInversionsSlow(int[] a) {
        long count = 0;
        for (int i = 0; i < a.length; i++) {
            for (int j = i + 1; j < a.length; j++) {
                if (a[i] > a[j]) count++;
            }
        }
        return count;
    }

    public static void main(String[] args) {
        int[] sample = {5, 3, 8, 1, 9, 2};
        int[] sorted = sort(sample);
        System.out.println("sorted      : " + Arrays.toString(sorted));
        System.out.println("inversions  : " + inversions);
        System.out.println("matches brute force : " + (inversions == countInversionsSlow(sample)));

        int[] alreadySorted = {1, 2, 3, 4, 5};
        sort(alreadySorted);
        System.out.println("already sorted has 0 inversions : " + (inversions == 0));

        int[] reversed = {5, 4, 3, 2, 1};
        sort(reversed);
        System.out.println("reversed has n*(n-1)/2 = 10     : " + (inversions == 10));

        Random rnd = new Random(11);
        int checked = 0;
        boolean allMatch = true;
        for (int trial = 0; trial < 300; trial++) {
            int n = rnd.nextInt(40);
            int[] arr = new int[n];
            for (int i = 0; i < n; i++) arr[i] = rnd.nextInt(50) - 25;
            int[] expected = arr.clone();
            Arrays.sort(expected);
            int[] got = sort(arr);
            allMatch &= Arrays.equals(got, expected) && inversions == countInversionsSlow(arr);
            checked++;
        }
        System.out.println("random arrays checked           : " + checked
                + ", sorted order and counts match : " + allMatch);
    }
}
