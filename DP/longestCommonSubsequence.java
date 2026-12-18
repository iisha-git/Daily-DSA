/*
 * Problem : Longest Common Subsequence — longest sequence of characters that appears
 *           in both strings, in order, not necessarily next to each other
 * LeetCode: https://leetcode.com/problems/longest-common-subsequence/
 *
 * Where this sits next to the other DP files:
 * zeroOneKnapsack, unboundedKnapsack and coinChange all fit in one row because they
 * walk a single capacity or amount. Two sequences need two positions, so this is the
 * first table in the folder: dp[i][j] is the answer for the first i characters of a
 * and the first j characters of b.
 *
 * Recurrence:
 *   if a[i-1] == b[j-1] : dp[i][j] = dp[i-1][j-1] + 1      (the match is safe to take)
 *   else                : dp[i][j] = max(dp[i-1][j], dp[i][j-1])
 * The else branch is the whole idea: when the characters differ, one of them is not
 * part of the answer, so drop a character from one side and keep the better result.
 *
 * Subsequence is not substring: "BCBA" is a subsequence of "ABCBDAB" even though its
 * letters are not adjacent, which is why this is not a sliding window problem.
 *
 * Time : O(n * m) | Space : O(n * m) for the table, which also lets us rebuild the
 *        actual subsequence instead of only its length
 */

import java.util.*;

public class longestCommonSubsequence {

    static int length(String a, String b) {
        int n = a.length(), m = b.length();
        int[][] dp = new int[n + 1][m + 1];
        for (int i = 1; i <= n; i++) {
            for (int j = 1; j <= m; j++) {
                if (a.charAt(i - 1) == b.charAt(j - 1)) {
                    dp[i][j] = dp[i - 1][j - 1] + 1;
                } else {
                    dp[i][j] = Math.max(dp[i - 1][j], dp[i][j - 1]);
                }
            }
        }
        return dp[n][m];
    }

    // Walk the table backwards from the bottom right corner to rebuild the letters.
    static String subsequence(String a, String b) {
        int n = a.length(), m = b.length();
        int[][] dp = new int[n + 1][m + 1];
        for (int i = 1; i <= n; i++) {
            for (int j = 1; j <= m; j++) {
                if (a.charAt(i - 1) == b.charAt(j - 1)) {
                    dp[i][j] = dp[i - 1][j - 1] + 1;
                } else {
                    dp[i][j] = Math.max(dp[i - 1][j], dp[i][j - 1]);
                }
            }
        }
        StringBuilder out = new StringBuilder();
        int i = n, j = m;
        while (i > 0 && j > 0) {
            if (a.charAt(i - 1) == b.charAt(j - 1)) {
                out.append(a.charAt(i - 1));
                i--;
                j--;
            } else if (dp[i - 1][j] >= dp[i][j - 1]) {
                i--;
            } else {
                j--;
            }
        }
        return out.reverse().toString();
    }

    // Try every subsequence of a and test it against b. Exponential, checker only.
    static int bruteForce(String a, String b) {
        int total = 1 << a.length();
        int best = 0;
        for (int mask = 0; mask < total; mask++) {
            StringBuilder pick = new StringBuilder();
            for (int i = 0; i < a.length(); i++) {
                if ((mask & (1 << i)) != 0) pick.append(a.charAt(i));
            }
            if (isSubsequence(pick.toString(), b)) best = Math.max(best, pick.length());
        }
        return best;
    }

    private static boolean isSubsequence(String small, String big) {
        int j = 0;
        for (int i = 0; i < big.length() && j < small.length(); i++) {
            if (big.charAt(i) == small.charAt(j)) j++;
        }
        return j == small.length();
    }

    public static void main(String[] args) {
        System.out.println("ABCBDAB vs BDCABA  (expected 4) : " + length("ABCBDAB", "BDCABA") + " as \"" + subsequence("ABCBDAB", "BDCABA") + "\"");
        System.out.println("AGGTAB vs GXTXAYB  (expected 4) : " + length("AGGTAB", "GXTXAYB") + " as \"" + subsequence("AGGTAB", "GXTXAYB") + "\"");
        System.out.println("same string        (expected 5) : " + length("HELLO", "HELLO"));
        System.out.println("empty vs abc       (expected 0) : " + length("", "abc"));

        Random rnd = new Random(17);
        int cases = 0;
        for (int t = 0; t < 300; t++) {
            String a = random(rnd, 1 + rnd.nextInt(10));
            String b = random(rnd, 1 + rnd.nextInt(10));
            int dp = length(a, b), brute = bruteForce(a, b);
            if (dp != brute) {
                System.out.println("MISMATCH a=" + a + " b=" + b + " dp=" + dp + " brute=" + brute);
                return;
            }
            if (subsequence(a, b).length() != dp) {
                System.out.println("REBUILD MISMATCH a=" + a + " b=" + b + " len=" + dp + " rebuilt=" + subsequence(a, b));
                return;
            }
            cases++;
        }
        System.out.println("random check                    : " + cases + " cases match brute force, rebuilt string length matches");
    }

    private static String random(Random rnd, int len) {
        StringBuilder s = new StringBuilder();
        for (int i = 0; i < len; i++) s.append((char) ('A' + rnd.nextInt(4)));
        return s.toString();
    }
}
