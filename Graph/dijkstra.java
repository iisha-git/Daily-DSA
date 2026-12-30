/*
 * Problem : Dijkstra — shortest distance from one node to every other node in a
 *           weighted graph whose edge weights are zero or positive
 * CP      : https://cp-algorithms.com/graph/dijkstra.html
 *
 * Why this is not BFS:
 * BFS finds the path with the fewest edges, which is only the shortest path when every
 * edge costs the same. Here an edge costs a weight, so the cheapest route can use more
 * hops. In the example in main, going through two cheap edges beats one direct edge,
 * and a BFS would report the direct one.
 *
 * Why the weights cannot be negative:
 * Dijkstra settles a node the first time it leaves the queue, on the promise that no
 * later route can be cheaper. One negative edge breaks that promise, because a longer
 * route can still turn out cheaper. Graphs with negative edges need Bellman-Ford, which
 * is what the checker below uses.
 *
 * Approach:
 * 1. dist[src] = 0, everything else infinite.
 * 2. Push (0, src) into a min-heap ordered by distance.
 * 3. Pop the closest unsettled node; if the popped distance is larger than the best
 *    known distance, that entry is stale and is skipped.
 * 4. For every neighbour, relax: if dist[u] + weight < dist[v], update and push.
 * Each node can be pushed more than once; the stale check keeps that harmless.
 *
 * Time : O((V + E) log V) | Space : O(V + E) for the graph, O(V) for the distances
 */

import java.util.*;

public class dijkstra {

    static final int INF = Integer.MAX_VALUE / 2;

    // adj.get(u) holds {v, weight} pairs.
    static int[] shortestPaths(int n, List<int[]>[] adj, int src) {
        int[] dist = new int[n];
        Arrays.fill(dist, INF);
        dist[src] = 0;
        PriorityQueue<int[]> pq = new PriorityQueue<>(Comparator.comparingInt(a -> a[0]));
        pq.add(new int[]{0, src});
        while (!pq.isEmpty()) {
            int[] top = pq.poll();
            int d = top[0], u = top[1];
            if (d > dist[u]) continue;
            for (int[] edge : adj[u]) {
                int v = edge[0], w = edge[1];
                if (dist[u] + w < dist[v]) {
                    dist[v] = dist[u] + w;
                    pq.add(new int[]{dist[v], v});
                }
            }
        }
        return dist;
    }

    // Bellman-Ford, O(V * E). Slower, but it does not rely on settling order, so it is
    // a fair checker for non-negative graphs.
    static int[] bellmanFord(int n, int[][] edges, int src) {
        int[] dist = new int[n];
        Arrays.fill(dist, INF);
        dist[src] = 0;
        for (int round = 0; round < n - 1; round++) {
            boolean changed = false;
            for (int[] e : edges) {
                int u = e[0], v = e[1], w = e[2];
                if (dist[u] != INF && dist[u] + w < dist[v]) {
                    dist[v] = dist[u] + w;
                    changed = true;
                }
            }
            if (!changed) break;
        }
        return dist;
    }

    public static void main(String[] args) {
        // 6 nodes, 0 is the source.
        int n = 6;
        int[][] edges = {
                {0, 1, 7}, {0, 2, 9}, {0, 5, 14},
                {1, 2, 10}, {1, 3, 15},
                {2, 3, 11}, {2, 5, 2},
                {3, 4, 6}, {5, 4, 9}
        };
        List<int[]>[] adj = build(n, edges);
        int[] dist = shortestPaths(n, adj, 0);
        System.out.println("distances from 0 (expected 0,7,9,20,20,11) : " + Arrays.toString(dist));
        System.out.println("node 4 is 20: 0->2->5->4 costs 9+2+9, cheaper than 0->2->3->4 at 9+11+6");
        System.out.println("unreachable node stays infinite          : " + Arrays.toString(shortestPaths(2, build(2, new int[][]{{0, 0, 1}}), 0)));

        // The case BFS gets wrong: one direct edge of weight 9, or two edges of weight 2.
        int[][] cheap = {{0, 1, 2}, {1, 2, 2}, {0, 2, 9}};
        int[] d2 = shortestPaths(3, build(3, cheap), 0);
        System.out.println("direct 9 vs two hops of 2 (expected 4)   : " + d2[2]);

        Random rnd = new Random(23);
        int cases = 0;
        for (int t = 0; t < 300; t++) {
            int nodes = 2 + rnd.nextInt(6);
            List<int[]> list = new ArrayList<>();
            for (int i = 0; i < nodes; i++) {
                for (int j = 0; j < nodes; j++) {
                    if (i != j && rnd.nextInt(4) == 0) list.add(new int[]{i, j, 1 + rnd.nextInt(9)});
                }
            }
            int[][] es = list.toArray(new int[0][]);
            int src = rnd.nextInt(nodes);
            int[] a = shortestPaths(nodes, build(nodes, es), src);
            int[] b = bellmanFord(nodes, es, src);
            if (!Arrays.equals(a, b)) {
                System.out.println("MISMATCH nodes=" + nodes + " src=" + src + " dijkstra=" + Arrays.toString(a) + " bellman=" + Arrays.toString(b));
                return;
            }
            cases++;
        }
        System.out.println("random check                             : " + cases + " graphs match Bellman-Ford");
    }

    @SuppressWarnings("unchecked")
    private static List<int[]>[] build(int n, int[][] edges) {
        List<int[]>[] adj = new List[n];
        for (int i = 0; i < n; i++) adj[i] = new ArrayList<>();
        for (int[] e : edges) adj[e[0]].add(new int[]{e[1], e[2]});
        return adj;
    }
}
