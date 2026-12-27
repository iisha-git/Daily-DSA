/*
 * Problem : Topological order — list the nodes of a directed graph so that every
 *           edge u -> v puts u before v, or report that no such order exists
 * CP      : https://cp-algorithms.com/graph/topological-sort.html
 *
 * Why the order only exists for a DAG:
 * If the graph has a cycle, the nodes in that cycle each wait for another node in
 * the same cycle, so at least one of them can never be released. Kahn's algorithm
 * notices this without any special case: it simply finishes with fewer nodes in the
 * order than the graph has.
 *
 * Why a queue of zero-indegree nodes works:
 * A node with no incoming edges can be first, because nothing has to come before it.
 * Removing it can only lower the indegree of its neighbours, so the moment a neighbour
 * reaches zero it becomes safe to place. That is the whole algorithm.
 *
 * Approach:
 * 1. Count indegrees.
 * 2. Put every node with indegree 0 into a queue.
 * 3. Pop, append to the order, and decrement each neighbour's indegree, queueing any
 *    that reach zero.
 * 4. If the order holds fewer than n nodes, the graph has a cycle.
 *
 * Time : O(V + E) | Space : O(V + E)
 */

import java.util.*;

public class topologicalSort {

    // Returns a valid order, or a list shorter than n when the graph has a cycle.
    static List<Integer> kahn(int n, List<List<Integer>> adj) {
        int[] indegree = new int[n];
        for (int u = 0; u < n; u++) {
            for (int v : adj.get(u)) indegree[v]++;
        }
        Deque<Integer> queue = new ArrayDeque<>();
        for (int u = 0; u < n; u++) {
            if (indegree[u] == 0) queue.add(u);
        }
        List<Integer> order = new ArrayList<>();
        while (!queue.isEmpty()) {
            int u = queue.poll();
            order.add(u);
            for (int v : adj.get(u)) {
                if (--indegree[v] == 0) queue.add(v);
            }
        }
        return order;
    }

    // Independent check: every edge must point forward in the order.
    static boolean respectsEdges(List<Integer> order, List<List<Integer>> adj) {
        int n = adj.size();
        int[] pos = new int[n];
        Arrays.fill(pos, -1);
        for (int i = 0; i < order.size(); i++) pos[order.get(i)] = i;
        for (int u = 0; u < n; u++) {
            if (pos[u] < 0) continue;
            for (int v : adj.get(u)) {
                if (pos[v] < 0 || pos[u] >= pos[v]) return false;
            }
        }
        return true;
    }

    static List<List<Integer>> emptyGraph(int n) {
        List<List<Integer>> adj = new ArrayList<>();
        for (int i = 0; i < n; i++) adj.add(new ArrayList<>());
        return adj;
    }

    public static void main(String[] args) {
        // Course-schedule style example: 5 must come before 2, 2 before 3, and so on.
        List<List<Integer>> sample = emptyGraph(7);
        sample.get(0).add(2);
        sample.get(1).add(2);
        sample.get(2).add(3);
        sample.get(3).add(4);
        sample.get(5).add(4);
        sample.get(6).add(0);
        List<Integer> order = kahn(7, sample);
        System.out.println("order for the sample graph : " + order);
        System.out.println("order is complete and valid : "
                + (order.size() == 7 && respectsEdges(order, sample)));

        // A cycle of three nodes has no topological order at all.
        List<List<Integer>> cycle = emptyGraph(3);
        cycle.get(0).add(1);
        cycle.get(1).add(2);
        cycle.get(2).add(0);
        List<Integer> cycleOrder = kahn(3, cycle);
        System.out.println("cycle detected             : " + (cycleOrder.size() < 3)
                + " (order size " + cycleOrder.size() + " of 3)");

        // Random DAGs: edges only ever point forward in a random permutation, so the
        // result must always be a full, valid order.
        Random rnd = new Random(7);
        int checked = 0;
        boolean allValid = true;
        for (int trial = 0; trial < 300; trial++) {
            int n = 2 + rnd.nextInt(9);
            List<List<Integer>> adj = emptyGraph(n);
            List<Integer> shuffled = new ArrayList<>();
            for (int i = 0; i < n; i++) shuffled.add(i);
            Collections.shuffle(shuffled, rnd);
            for (int i = 0; i < n; i++) {
                for (int j = i + 1; j < n; j++) {
                    if (rnd.nextInt(100) < 30) adj.get(shuffled.get(i)).add(shuffled.get(j));
                }
            }
            List<Integer> result = kahn(n, adj);
            allValid &= result.size() == n && respectsEdges(result, adj);
            checked++;
        }
        System.out.println("random DAGs checked        : " + checked
                + ", every order valid : " + allValid);
    }
}
