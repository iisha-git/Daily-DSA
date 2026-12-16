/*
 * Problem : Unbounded Knapsack — an item can be taken as many times as it fits
 * GFG     : https://www.geeksforgeeks.org/unbounded-knapsack-repetition-items-allowed/
 *
 * How it differs from zeroOneKnapsack.java next door:
 * both keep dp[c] = best value at capacity c, and both run the same recurrence
 *      dp[c] = max(dp[c], val[i] + dp[c - wt[i]])
 * The only difference is the direction of the capacity loop. 0/1 walks DOWN from W,
 * so dp[c - wt[i]] still belongs to the previous item and one item can be used once.
 * Here we walk UP from wt[i] to W, so dp[c - wt[i]] already contains item i and the
 * item can be used again. Same code shape, opposite meaning.
 *
 * Where the two answers split: capacity 10 with items (value 5, weight 5) and
 * (value 9, weight 10). 0/1 can only take one of each, so it returns 9.
 * Unbounded takes the 5 twice and returns 10.
 *
 * Approach (bottom-up DP, one row):
 * dp[c] = best value reachable with capacity c using any number of the items seen so far.
 * For each item i, walk c from wt[i] up to W:
 *      dp[c] = max(dp[c], val[i] + dp[c - wt[i]])
 *
 * Time : O(n * W) | Space : O(W)
 */

import java.util.*;

public class unboundedKnapsack {

    static int knapsack(int[] val, int[] wt, int W) {
        int[] dp = new int[W + 1];
        for (int i = 0; i < val.length; i++) {
            for (int c = wt[i]; c <= W; c++) {
                dp[c] = Math.max(dp[c], val[i] + dp[c - wt[i]]);
            }
        }
        return dp[W];
    }

    // Try every order of taking items, allowing repeats. Exponential, checker only.
    static int bruteForce(int[] val, int[] wt, int W) {
        if (W <= 0) return 0;
        int best = 0;
        for (int i = 0; i < val.length; i++) {
            if (wt[i] <= W) best = Math.max(best, val[i] + bruteForce(val, wt, W - wt[i]));
        }
        return best;
    }

    public static void main(String[] args) {
        int[] v1 = {5, 9};
        int[] w1 = {5, 10};
        System.out.println("split example, capacity 10 (expected 10, 0/1 gives 9) : " + knapsack(v1, w1, 10));

        // Rod cutting: one rod of length 8, pieces worth 1, 5, 8, 9 at lengths 1, 2, 3, 4.
        // The best cut is 3 + 3 + 2, worth 8 + 8 + 5 = 21.
        int[] v2 = {1, 5, 8, 9};
        int[] w2 = {1, 2, 3, 4};
        System.out.println("rod of length 8 (expected 21: 3+3+2)               : " + knapsack(v2, w2, 8));

        Random rnd = new Random(11);
        int cases = 0;
        for (int t = 0; t < 500; t++) {
            int n = 1 + rnd.nextInt(5);
            int cap = rnd.nextInt(21);
            int[] v = new int[n], w = new int[n];
            for (int i = 0; i < n; i++) {
                v[i] = 1 + rnd.nextInt(30);
                w[i] = 1 + rnd.nextInt(7);
            }
            int dp = knapsack(v, w, cap), brute = bruteForce(v, w, cap);
            if (dp != brute) {
                System.out.println("MISMATCH n=" + n + " cap=" + cap + " dp=" + dp + " brute=" + brute);
                return;
            }
            cases++;
        }
        System.out.println("random check                                       : " + cases + " cases match brute force");
    }
}
