/*
 * Problem : Edit Distance — fewest single-character operations that turn one word
 *           into another, where an operation is insert, delete or replace
 * LeetCode: https://leetcode.com/problems/edit-distance/
 *
 * Where this sits next to the other DP files:
 * longestCommonSubsequence.java already keeps a table over two strings. This one keeps
 * the same shape and changes what a cell means: not "how long is the shared part" but
 * "how many edits separate these prefixes". The base row and column are no longer zero,
 * because turning "abc" into "" costs three deletes.
 *
 * Recurrence:
 *   base : dp[i][0] = i (delete all of a), dp[0][j] = j (insert all of b)
 *   match: dp[i][j] = dp[i-1][j-1]                        (nothing to pay)
 *   else : dp[i][j] = 1 + min( dp[i-1][j],    delete a[i-1]
 *                              dp[i][j-1],    insert b[j-1]
 *                              dp[i-1][j-1] ) replace a[i-1] with b[j-1]
 *
 * If replace were not allowed, the answer would be exactly a.length() + b.length()
 * minus twice the longest common subsequence, which is the link back to the LCS file.
 *
 * Time : O(n * m) | Space : O(n * m), and the table can be rebuilt into the actual
 *        edit script if you walk it backwards, the way LCS rebuilds its string
 */

import java.util.*;

public class editDistance {

    static int distance(String a, String b) {
        int n = a.length(), m = b.length();
        int[][] dp = new int[n + 1][m + 1];
        for (int i = 0; i <= n; i++) dp[i][0] = i;
        for (int j = 0; j <= m; j++) dp[0][j] = j;
        for (int i = 1; i <= n; i++) {
            for (int j = 1; j <= m; j++) {
                if (a.charAt(i - 1) == b.charAt(j - 1)) {
                    dp[i][j] = dp[i - 1][j - 1];
                } else {
                    dp[i][j] = 1 + Math.min(dp[i - 1][j - 1], Math.min(dp[i - 1][j], dp[i][j - 1]));
                }
            }
        }
        return dp[n][m];
    }

    // Try every operation at every step. Exponential, checker only.
    static int bruteForce(String a, String b) {
        return brute(a, a.length(), b, b.length());
    }

    private static int brute(String a, int i, String b, int j) {
        if (i == 0) return j;
        if (j == 0) return i;
        if (a.charAt(i - 1) == b.charAt(j - 1)) return brute(a, i - 1, b, j - 1);
        int replace = brute(a, i - 1, b, j - 1);
        int delete = brute(a, i - 1, b, j);
        int insert = brute(a, i, b, j - 1);
        return 1 + Math.min(replace, Math.min(delete, insert));
    }

    public static void main(String[] args) {
        System.out.println("horse -> ros         (expected 3) : " + distance("horse", "ros"));
        System.out.println("intention -> execution (expected 5): " + distance("intention", "execution"));
        System.out.println("kitten -> sitting    (expected 3) : " + distance("kitten", "sitting"));
        System.out.println("same word            (expected 0) : " + distance("ishasingh", "ishasingh"));
        System.out.println("empty -> abc         (expected 3) : " + distance("", "abc"));

        Random rnd = new Random(19);
        int cases = 0;
        for (int t = 0; t < 300; t++) {
            String a = random(rnd, rnd.nextInt(8));
            String b = random(rnd, rnd.nextInt(8));
            int dp = distance(a, b), brute = bruteForce(a, b);
            if (dp != brute) {
                System.out.println("MISMATCH a=\"" + a + "\" b=\"" + b + "\" dp=" + dp + " brute=" + brute);
                return;
            }
            cases++;
        }
        System.out.println("random check         : " + cases + " cases match brute force");
    }

    private static String random(Random rnd, int len) {
        StringBuilder s = new StringBuilder();
        for (int i = 0; i < len; i++) s.append((char) ('a' + rnd.nextInt(4)));
        return s.toString();
    }
}
