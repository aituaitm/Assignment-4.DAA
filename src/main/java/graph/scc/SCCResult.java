package graph.scc;

import java.util.List;

public class SCCResult {
    public final List<List<Integer>> components;

    public SCCResult(List<List<Integer>> components) {
        this.components = components;
    }

    public void print() {
        System.out.println("SCCs (count=" + components.size() + ") and sizes:");
        for (int i = 0; i < components.size(); i++) {
            List<Integer> comp = components.get(i);
            System.out.println("  comp " + i + " size=" + comp.size() + " nodes=" + comp);
        }
    }
}
