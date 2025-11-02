package graph.topo;

import java.util.*;

public class TopologicalSorter {
    public long pushes = 0;
    public long pops = 0;

    public List<Integer> kahnTopologicalOrder(List<List<int[]>> adj) {
        int n = adj.size();
        int[] indeg = new int[n];
        for (int u = 0; u < n; u++) {
            for (int[] pair : adj.get(u)) {
                indeg[pair[0]]++;
            }
        }
        Deque<Integer> q = new ArrayDeque<>();
        for (int i = 0; i < n; i++) {
            if (indeg[i] == 0) { q.add(i); pushes++; }
        }
        List<Integer> order = new ArrayList<>();
        while (!q.isEmpty()) {
            int u = q.remove();
            pops++;
            order.add(u);
            for (int[] pair : adj.get(u)) {
                int v = pair[0];
                indeg[v]--;
                if (indeg[v] == 0) {
                    q.add(v); pushes++;
                }
            }
        }
        if (order.size() != n) {
            return Collections.emptyList();
        }
        return order;
    }
}
