/*
 * Problem : Coin Change — fewest coins that add up to an amount, each coin reusable
 * LeetCode: https://leetcode.com/problems/coin-change/
 *
 * Where this sits next to the two knapsack files:
 * zeroOneKnapsack.java maximises value with each item once, unboundedKnapsack.java
 * maximises value with repeats, and this one minimises a count with repeats. The loop
 * shape is yesterday's upward walk, the change is max -> min plus a sentinel for
 * "no way to make this amount yet".
 *
 * Why greedy fails: coins {1, 3, 4}, amount 6. Greedy takes the 4 first, then 1 and 1,
 * and needs 3 coins. The answer is 2, from 3 + 3. Greedy is only correct for coin
 * systems like {1, 5, 10, 25}; the DP does not care what the coins are.
 *
 * Approach (bottom-up DP, one row):
 * dp[a] = fewest coins that make exactly a, dp[0] = 0, everything else INF.
 * For each coin, walk a from coin up to amount:
 *      dp[a] = min(dp[a], dp[a - coin] + 1)
 * The upward walk lets a coin be reused, exactly like unboundedKnapsack.java.
 * If dp[amount] is still INF, the amount cannot be made and the answer is -1.
 *
 * Time : O(coins * amount) | Space : O(amount)
 */

import java.util.*;

public class coinChange {

    static int coinChange(int[] coins, int amount) {
        final int INF = amount + 1;
        int[] dp = new int[amount + 1];
        Arrays.fill(dp, INF);
        dp[0] = 0;
        for (int coin : coins) {
            for (int a = coin; a <= amount; a++) {
                dp[a] = Math.min(dp[a], dp[a - coin] + 1);
            }
        }
        return dp[amount] == INF ? -1 : dp[amount];
    }

    // Greedy, largest coin first. Only here to show where it goes wrong.
    static int greedy(int[] coins, int amount) {
        int[] sorted = coins.clone();
        Arrays.sort(sorted);
        int left = amount, used = 0;
        for (int i = sorted.length - 1; i >= 0; i--) {
            while (sorted[i] <= left) {
                left -= sorted[i];
                used++;
            }
        }
        return left == 0 ? used : -1;
    }

    // Try every coin at every step. Exponential, checker only.
    static int bruteForce(int[] coins, int amount) {
        int best = brute(coins, amount);
        return best == Integer.MAX_VALUE ? -1 : best;
    }

    private static int brute(int[] coins, int amount) {
        if (amount == 0) return 0;
        int best = Integer.MAX_VALUE;
        for (int coin : coins) {
            if (coin <= amount) {
                int rest = brute(coins, amount - coin);
                if (rest != Integer.MAX_VALUE) best = Math.min(best, rest + 1);
            }
        }
        return best;
    }

    public static void main(String[] args) {
        System.out.println("coins {1,2,5}, amount 11 (expected 3: 5+5+1) : " + coinChange(new int[]{1, 2, 5}, 11));

        int[] trap = {1, 3, 4};
        System.out.println("greedy on {1,3,4}, amount 6 (wrong, 3)      : " + greedy(trap, 6));
        System.out.println("dp on {1,3,4}, amount 6 (right, 2: 3+3)     : " + coinChange(trap, 6));

        System.out.println("coins {2}, amount 3 (expected -1)           : " + coinChange(new int[]{2}, 3));
        System.out.println("amount 0 (expected 0)                       : " + coinChange(new int[]{5}, 0));

        Random rnd = new Random(13);
        int cases = 0;
        for (int t = 0; t < 500; t++) {
            int n = 1 + rnd.nextInt(5);
            int amount = rnd.nextInt(31);
            int[] coins = new int[n];
            for (int i = 0; i < n; i++) coins[i] = 1 + rnd.nextInt(12);
            int dp = coinChange(coins, amount), brute = bruteForce(coins, amount);
            if (dp != brute) {
                System.out.println("MISMATCH coins=" + Arrays.toString(coins) + " amount=" + amount + " dp=" + dp + " brute=" + brute);
                return;
            }
            cases++;
        }
        System.out.println("random check                                : " + cases + " cases match brute force");
    }
}
