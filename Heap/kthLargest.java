/*
 * Problem : K-th largest element — find the k-th biggest value in an unsorted array
 * CP      : https://cp-algorithms.com/data_structures/heap.html
 *
 * Why not sort the whole array:
 * Sorting costs O(n log n) and orders everything, but only one element is wanted. A
 * heap of size k keeps just the k largest seen so far, which costs O(n log k). For a
 * million numbers and k = 10 that is a big difference.
 *
 * Why a min-heap and not a max-heap:
 * The weakest of the current k largest is the one worth remembering, because it is the
 * next to be pushed out. A min-heap puts exactly that element at the top, so the check
 * is one comparison against peek.
 *
 * Approach:
 * 1. Push the first k numbers into a min-heap.
 * 2. For each remaining number, if it is bigger than the heap's top, replace the top.
 * 3. The top of the heap at the end is the k-th largest.
 *
 * Time : O(n log k) | Space : O(k)
 */

import java.util.*;

public class kthLargest {

    static int find(int[] nums, int k) {
        if (k < 1 || k > nums.length) {
            throw new IllegalArgumentException("k out of range: " + k);
        }
        PriorityQueue<Integer> heap = new PriorityQueue<>();
        for (int value : nums) {
            if (heap.size() < k) {
                heap.add(value);
            } else if (value > heap.peek()) {
                heap.poll();
                heap.add(value);
            }
        }
        return heap.peek();
    }

    // Straightforward reference: sort a copy and read from the end.
    static int findSlow(int[] nums, int k) {
        int[] copy = nums.clone();
        Arrays.sort(copy);
        return copy[copy.length - k];
    }

    public static void main(String[] args) {
        int[] sample = {3, 2, 1, 5, 6, 4};
        System.out.println("k = 2 of [3,2,1,5,6,4] : " + find(sample, 2) + " (expected 5)");
        System.out.println("k = 1 is the maximum    : " + find(sample, 1) + " (expected 6)");
        System.out.println("k = n is the minimum    : " + find(sample, 6) + " (expected 1)");

        int[] duplicates = {4, 4, 4, 3, 2};
        System.out.println("duplicates, k = 3       : " + find(duplicates, 3) + " (expected 4)");

        Random rnd = new Random(3);
        int checked = 0;
        boolean allMatch = true;
        for (int trial = 0; trial < 300; trial++) {
            int n = 1 + rnd.nextInt(30);
            int[] arr = new int[n];
            for (int i = 0; i < n; i++) arr[i] = rnd.nextInt(60) - 30;
            int k = 1 + rnd.nextInt(n);
            allMatch &= find(arr, k) == findSlow(arr, k);
            checked++;
        }
        System.out.println("random arrays checked   : " + checked
                + ", heap answer matches sorted answer : " + allMatch);

        try {
            find(sample, 7);
            System.out.println("out of range k rejected : NO");
        } catch (IllegalArgumentException e) {
            System.out.println("out of range k rejected : yes");
        }
    }
}
