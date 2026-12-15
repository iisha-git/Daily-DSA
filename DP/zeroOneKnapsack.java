/*
 * Problem : 0/1 Knapsack — every item is taken whole or left behind
 * GFG     : https://www.geeksforgeeks.org/0-1-knapsack-problem-dp-10/
 *
 * Why the greedy answer next door does not work here:
 * fractionalKnapsack.java in this repo sorts by value/weight and is correct because
 * an item can be cut. Once items are whole, the best ratio can be a trap.
 * Capacity 10, items (value 12, weight 7), (value 8, weight 5), (value 8, weight 5):
 * ratios are 1.71, 1.6, 1.6, so greedy takes the 12 first, has 3 kg left, fits
 * nothing else and returns 12. The two 8s weigh exactly 10 and are worth 16.
 *
 * Approach (bottom-up DP, one row):
 * dp[c] = best value reachable with capacity c using the items seen so far.
 * For each item i, walk c from W down to wt[i]:
 *      dp[c] = max(dp[c], val[i] + dp[c - wt[i]])
 * The downward walk is the whole trick: dp[c - wt[i]] still belongs to the
 * previous item when it is read, so one item can never be counted twice.
 * Walking upward instead would turn this into the unbounded knapsack.
 *
 * Time : O(n * W) | Space : O(W)
 */

import java.util.*;

public class zeroOneKnapsack {

    static int knapsack(int[] val, int[] wt, int W) {
        int[] dp = new int[W + 1];
        for (int i = 0; i < val.length; i++) {
            for (int c = W; c >= wt[i]; c--) {
                dp[c] = Math.max(dp[c], val[i] + dp[c - wt[i]]);
            }
        }
        return dp[W];
    }

    // Greedy by ratio. Only here to show where it goes wrong, not a solution.
    static int greedyByRatio(int[] val, int[] wt, int W) {
        int n = val.length;
        Integer[] order = new Integer[n];
        for (int i = 0; i < n; i++) order[i] = i;
        Arrays.sort(order, (a, b) -> Double.compare(val[b] / (double) wt[b], val[a] / (double) wt[a]));
        int capacity = W, total = 0;
        for (int idx : order) {
            if (wt[idx] <= capacity) {
                capacity -= wt[idx];
                total += val[idx];
            }
        }
        return total;
    }

    // Try every subset. Exponential, used only to check knapsack() on small inputs.
    static int bruteForce(int[] val, int[] wt, int W) {
        return bruteForce(val, wt, W, 0);
    }

    private static int bruteForce(int[] val, int[] wt, int W, int i) {
        if (i == val.length) return 0;
        int skip = bruteForce(val, wt, W, i + 1);
        int take = wt[i] <= W ? val[i] + bruteForce(val, wt, W - wt[i], i + 1) : 0;
        return Math.max(skip, take);
    }

    public static void main(String[] args) {
        int[] val = {60, 100, 120};
        int[] wt = {10, 20, 30};
        System.out.println("sample, capacity 50 (expected 220) : " + knapsack(val, wt, 50));

        int[] gv = {12, 8, 8};
        int[] gw = {7, 5, 5};
        System.out.println("greedy on the trap (wrong, 12)     : " + greedyByRatio(gv, gw, 10));
        System.out.println("dp on the trap (right, 16)         : " + knapsack(gv, gw, 10));

        Random rnd = new Random(7);
        int cases = 0;
        for (int t = 0; t < 500; t++) {
            int n = 1 + rnd.nextInt(10);
            int cap = rnd.nextInt(26);
            int[] v = new int[n], w = new int[n];
            for (int i = 0; i < n; i++) {
                v[i] = 1 + rnd.nextInt(40);
                w[i] = 1 + rnd.nextInt(12);
            }
            int dp = knapsack(v, w, cap), brute = bruteForce(v, w, cap);
            if (dp != brute) {
                System.out.println("MISMATCH n=" + n + " cap=" + cap + " dp=" + dp + " brute=" + brute);
                return;
            }
            cases++;
        }
        System.out.println("random check                       : " + cases + " cases match brute force");
    }
}
