package graph.topo;

import graph.scc.SCCResult;

import java.util.*;

public class CondensationGraph {
    private final int originalN;
    private final List<List<int[]>> originalAdj;
    private final SCCResult sccResult;
    public final int[] compOfVertex;
    public final List<Set<Integer>> compAdjSet;
    public final List<List<int[]>> compAdj;

    public CondensationGraph(List<List<int[]>> originalAdj, SCCResult sccResult) {
        this.originalAdj = originalAdj;
        this.originalN = originalAdj.size();
        this.sccResult = sccResult;
        int k = sccResult.components.size();
        compOfVertex = new int[originalN];
        Arrays.fill(compOfVertex, -1);
        for (int i = 0; i < k; i++) {
            for (int v : sccResult.components.get(i)) {
                compOfVertex[v] = i;
            }
        }
        compAdjSet = new ArrayList<>(k);
        for (int i = 0; i < k; i++) compAdjSet.add(new HashSet<>());
        for (int u = 0; u < originalN; u++) {
            int cu = compOfVertex[u];
            for (int[] pair : originalAdj.get(u)) {
                int v = pair[0];
                int cv = compOfVertex[v];
                if (cu != cv) {
                    compAdjSet.get(cu).add(cv);
                }
            }
        }
        compAdj = new ArrayList<>();
        for (int i = 0; i < k; i++) {
            List<int[]> list = new ArrayList<>();
            for (int to : compAdjSet.get(i)) {
                list.add(new int[]{to, 1});
            }
            compAdj.add(list);
        }
    }

    public int componentsCount() {
        return sccResult.components.size();
    }

    public void print() {
        int k = componentsCount();
        System.out.println("Condensation DAG components = " + k);
        System.out.println("Mapping original vertex -> component:");
        for (int v = 0; v < compOfVertex.length; v++) {
            System.out.println("  vertex " + v + " -> comp " + compOfVertex[v]);
        }
        System.out.println("Condensation edges (component-level):");
        for (int u = 0; u < compAdj.size(); u++) {
            for (int[] p : compAdj.get(u)) {
                System.out.println("  comp " + u + " -> comp " + p[0]);
            }
        }
    }

    public List<Integer> expandComponentsToOriginalOrder(List<Integer> compOrder) {
        List<Integer> expanded = new ArrayList<>();
        for (int compId : compOrder) {
            List<Integer> members = sccResult.components.get(compId);
            expanded.addAll(members);
        }
        return expanded;
    }
}
