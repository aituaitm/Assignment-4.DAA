package graph.scc;

import java.util.*;
import graph.dagsp.DAGMetrics;

public class TarjanSCC {
    private final List<List<int[]>> adj;
    private int n;

    public long dfsVisits = 0;
    public long dfsEdges = 0;
    private int time = 0;
    private int[] disc;
    private int[] low;
    private boolean[] inStack;
    private Deque<Integer> stack;
    private List<List<Integer>> components;

    public TarjanSCC(List<List<int[]>> adj) {
        this.adj = adj;
        this.n = adj.size();
    }

    public SCCResult computeSCC() {
        disc = new int[n];
        Arrays.fill(disc, -1);
        low = new int[n];
        inStack = new boolean[n];
        stack = new ArrayDeque<>();
        components = new ArrayList<>();

        for (int i = 0; i < n; i++) {
            if (disc[i] == -1) {
                dfs(i);
            }
        }
        return new SCCResult(components);
    }

    private void dfs(int u) {
        dfsVisits++;
        disc[u] = low[u] = time++;
        stack.push(u);
        inStack[u] = true;

        for (int[] pair : adj.get(u)) {
            dfsEdges++;
            int v = pair[0];
            if (disc[v] == -1) {
                dfs(v);
                low[u] = Math.min(low[u], low[v]);
            } else if (inStack[v]) {
                low[u] = Math.min(low[u], disc[v]);
            }
        }

        if (low[u] == disc[u]) {
            List<Integer> comp = new ArrayList<>();
            while (true) {
                int w = stack.pop();
                inStack[w] = false;
                comp.add(w);
                if (w == u) break;
            }
            components.add(comp);
        }
    }
}
