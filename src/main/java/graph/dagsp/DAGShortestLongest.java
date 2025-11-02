package graph.dagsp;

import java.util.*;

public class DAGShortestLongest {

    public static class SSSPResult {
        public final long[] dist;
        public final int[] parent;
        public final DAGMetrics metrics;
        public SSSPResult(long[] dist, int[] parent, DAGMetrics metrics) {
            this.dist = dist; this.parent = parent; this.metrics = metrics;
        }
    }

    public SSSPResult computeSingleSourceShortest(List<List<int[]>> adj, List<Integer> topoOrder, int source) {
        int n = adj.size();
        long[] dist = new long[n];
        int[] parent = new int[n];
        Arrays.fill(dist, Long.MAX_VALUE);
        Arrays.fill(parent, -1);
        DAGMetrics metrics = new DAGMetrics();

        dist[source] = 0;
        for (int u : topoOrder) {
            metrics.nodesVisited++;
            if (dist[u] == Long.MAX_VALUE) continue;
            for (int[] pair : adj.get(u)) {
                metrics.edgesExamined++;
                int v = pair[0];
                long w = pair[1];
                metrics.relaxations++;
                if (dist[u] + w < dist[v]) {
                    dist[v] = dist[u] + w;
                    parent[v] = u;
                }
            }
        }
        return new SSSPResult(dist, parent, metrics);
    }

    public SSSPResult computeLongestPath(List<List<int[]>> adj, List<Integer> topoOrder) {
        int n = adj.size();
        long[] dist = new long[n];
        int[] parent = new int[n];
        Arrays.fill(dist, Long.MIN_VALUE);
        Arrays.fill(parent, -1);
        DAGMetrics metrics = new DAGMetrics();

        for (int u = 0; u < n; u++) dist[u] = 0;

        for (int u : topoOrder) {
            metrics.nodesVisited++;
            if (dist[u] == Long.MIN_VALUE) continue;
            for (int[] pair : adj.get(u)) {
                metrics.edgesExamined++;
                int v = pair[0];
                long w = pair[1];
                metrics.relaxations++;
                if (dist[u] + w > dist[v]) {
                    dist[v] = dist[u] + w;
                    parent[v] = u;
                }
            }
        }
        return new SSSPResult(dist, parent, metrics);
    }

    public static List<Integer> reconstructPath(int[] parent, int t) {
        List<Integer> path = new ArrayList<>();
        for (int cur = t; cur != -1; cur = parent[cur]) {
            path.add(cur);
        }
        Collections.reverse(path);
        return path;
    }
}
