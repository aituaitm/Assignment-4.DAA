package app;

import com.fasterxml.jackson.databind.ObjectMapper;
import graph.dagsp.DAGShortestLongest;
import graph.dagsp.DAGMetrics;
import graph.scc.SCCResult;
import graph.scc.TarjanSCC;
import graph.topo.CondensationGraph;
import graph.topo.TopologicalSorter;
import util.JsonGraph;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;

public class Main {
    private static List<List<int[]>> buildAdj(JsonGraph g) {
        int n = g.n;
        List<List<int[]>> adj = new ArrayList<>(n);
        for (int i = 0; i < n; i++) adj.add(new ArrayList<>());
        if (g.edges != null) {
            for (JsonGraph.Edge e : g.edges) {
                if (e.u < 0 || e.u >= n || e.v < 0 || e.v >= n) continue;
                adj.get(e.u).add(new int[]{e.v, (int)e.w});
            }
        }
        return adj;
    }

    private static void processFile(String file) throws Exception {
        System.out.println("\n\n============================================");
        System.out.println("Processing: " + file);
        ObjectMapper om = new ObjectMapper();
        JsonGraph g = om.readValue(new File(file), JsonGraph.class);

        System.out.println("Loaded graph: n=" + g.n + ", edges=" + (g.edges==null?0:g.edges.size()) + ", weight_model=" + g.weight_model + ", source=" + g.source);

        List<List<int[]>> adj = buildAdj(g);

        long t0 = System.nanoTime();
        TarjanSCC tarjan = new TarjanSCC(adj);
        SCCResult scc = tarjan.computeSCC();
        long t1 = System.nanoTime();

        System.out.println("\n--- SCC ---");
        scc.print();
        System.out.printf("SCC time (ms): %.3f%n", (t1 - t0) / 1_000_000.0);
        System.out.println("Counters: dfsVisits=" + tarjan.dfsVisits + ", dfsEdges=" + tarjan.dfsEdges);

        t0 = System.nanoTime();
        CondensationGraph cg = new CondensationGraph(adj, scc);
        t1 = System.nanoTime();
        System.out.println("\n--- Condensation DAG ---");
        cg.print();
        System.out.printf("Condensation build time (ms): %.3f%n", (t1 - t0) / 1_000_000.0);

        TopologicalSorter topo = new TopologicalSorter();
        t0 = System.nanoTime();
        List<Integer> compOrder = topo.kahnTopologicalOrder(cg.compAdj);
        t1 = System.nanoTime();
        System.out.println("\n--- Topological Order on Condensation DAG ---");
        if (compOrder.isEmpty()) {
            System.out.println("Condensation graph has a cycle (unexpected).");
        } else {
            System.out.println("Component order: " + compOrder);
            List<Integer> derived = cg.expandComponentsToOriginalOrder(compOrder);
            System.out.println("Derived order of original tasks after SCC compression: " + derived);
            System.out.printf("Topo time (ms): %.3f, pushes=%d, pops=%d%n", (t1 - t0) / 1_000_000.0, topo.pushes, topo.pops);
        }

        DAGShortestLongest solver = new DAGShortestLongest();
        List<List<int[]>> dagAdj = cg.compAdj;
        List<Integer> dagTopo = compOrder;

        if (g.source != null) {
            int srcComp = cg.compOfVertex[g.source];
            System.out.println("\n--- Single-source shortest paths (component-level) ---");
            long s0 = System.nanoTime();
            DAGShortestLongest.SSSPResult sres = solver.computeSingleSourceShortest(dagAdj, dagTopo, srcComp);
            long s1 = System.nanoTime();
            System.out.printf("SSSP time (ms): %.3f, relaxations=%d, edgesExamined=%d%n", (s1 - s0) / 1_000_000.0, sres.metrics.relaxations, sres.metrics.edgesExamined);
            System.out.println("Distances (component-level):");
            for (int i = 0; i < sres.dist.length; i++) {
                System.out.println("  comp " + i + " dist=" + (sres.dist[i] == Long.MAX_VALUE ? "INF" : sres.dist[i]));
            }
            int example = -1;
            for (int i = 0; i < sres.dist.length; i++) {
                if (sres.dist[i] != Long.MAX_VALUE) { example = i; break; }
            }
            if (example != -1) {
                List<Integer> pathComp = DAGShortestLongest.reconstructPath(sres.parent, example);
                System.out.println("Example shortest path (component-level) to comp " + example + " : " + pathComp);
                List<Integer> expanded = new ArrayList<>();
                for (int comp : pathComp) {
                    expanded.addAll(scc.components.get(comp));
                }
                System.out.println("Expanded path (original vertices, by component members): " + expanded);
            } else {
                System.out.println("No reachable component from source component " + srcComp);
            }
        } else {
            System.out.println("\nSource not provided — skipping SSSP.");
        }

        System.out.println("\n--- Longest path (critical) on condensation DAG ---");
        long l0 = System.nanoTime();
        DAGShortestLongest.SSSPResult lres = solver.computeLongestPath(dagAdj, dagTopo);
        long l1 = System.nanoTime();
        long best = Long.MIN_VALUE;
        int bestNode = -1;
        for (int i = 0; i < lres.dist.length; i++) {
            if (lres.dist[i] > best) {
                best = lres.dist[i];
                bestNode = i;
            }
        }
        System.out.printf("Longest path time (ms): %.3f, relaxations=%d%n", (l1 - l0) / 1_000_000.0, lres.metrics.relaxations);
        if (bestNode == -1) {
            System.out.println("No path found.");
        } else {
            System.out.println("Longest path (component-level) length = " + best + " ending at component " + bestNode);
            List<Integer> compPath = DAGShortestLongest.reconstructPath(lres.parent, bestNode);
            System.out.println("Critical path (component indices): " + compPath);
            List<Integer> expandedPath = new ArrayList<>();
            for (int comp : compPath) expandedPath.addAll(scc.components.get(comp));
            System.out.println("Critical path expanded to original vertices (by component members): " + expandedPath);
        }

        System.out.println("=== Done processing " + file + " ===");
    }

    public static void main(String[] args) throws Exception {
        if (args.length > 0) {
            String f = args[0];
            processFile(f);
            return;
        }
        File dataDir = new File("data");
        if (!dataDir.exists() || !dataDir.isDirectory()) {
            System.out.println("No data/ directory found. Please put dataset json files into ./data/ or pass a path to a dataset as argument.");
            return;
        }
        String[] files = dataDir.list((dir, name) -> name.toLowerCase().endsWith(".json"));
        if (files == null || files.length == 0) {
            System.out.println("No JSON datasets found in data/.");
            return;
        }
        Arrays.sort(files);
        for (String fn : files) {
            processFile("data/" + fn);
        }
    }
}
