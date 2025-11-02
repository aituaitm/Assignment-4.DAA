package util;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;

import java.io.File;
import java.io.IOException;
import java.util.*;

public class DataGenerator {
    private static final Random rng = new Random(42);
    private final ObjectMapper om = new ObjectMapper().enable(SerializationFeature.INDENT_OUTPUT);

    public void generateAll() throws IOException {
        new File("data").mkdirs();
        generateSmall();
        generateMedium();
        generateLarge();
    }

    private void save(JsonGraph g, String name) throws IOException {
        om.writeValue(new File("data/" + name), g);
    }

    private void generateSmall() throws IOException {
        JsonGraph g1 = randomDAG(6, 6, 0.0);
        save(g1, "dataset_small_1.json");

        JsonGraph g2 = randomWithSCCs(8, 10, 2);
        save(g2, "dataset_small_2.json");

        JsonGraph g3 = randomGraph(10, 28, true);
        save(g3, "dataset_small_3.json");
    }

    private void generateMedium() throws IOException {
        JsonGraph g1 = randomWithSCCs(12, 20, 3);
        save(g1, "dataset_medium_1.json");
        JsonGraph g2 = randomDAG(15, 20, 0.0);
        save(g2, "dataset_medium_2.json");
        JsonGraph g3 = randomGraph(18, 60, true);
        save(g3, "dataset_medium_3.json");
    }

    private void generateLarge() throws IOException {
        JsonGraph g1 = randomDAG(25, 30, 0.0);
        save(g1, "dataset_large_1.json");
        JsonGraph g2 = randomWithSCCs(30, 80, 5);
        save(g2, "dataset_large_2.json");
        JsonGraph g3 = randomGraph(40, 200, true);
        save(g3, "dataset_large_3.json");
    }

    private JsonGraph randomDAG(int n, int edgesTarget, double extraProb) {
        List<JsonGraph.Edge> edges = new ArrayList<>();
        for (int u = 0; u < n; u++) {
            for (int v = u+1; v < n; v++) {
                if (rng.nextDouble() < 0.15 + extraProb) {
                    edges.add(new JsonGraph.Edge(u,v, 1 + rng.nextInt(10)));
                }
            }
        }
        Collections.shuffle(edges, rng);
        if (edges.size() > edgesTarget) edges = edges.subList(0, edgesTarget);
        JsonGraph g = new JsonGraph(true, n, edges, 0, "edge");
        return g;
    }

    private JsonGraph randomGraph(int n, int edgesTarget, boolean allowCycles) {
        List<JsonGraph.Edge> edges = new ArrayList<>();
        for (int i = 0; i < edgesTarget; i++) {
            int u = rng.nextInt(n);
            int v = rng.nextInt(n);
            if (!allowCycles && u == v) continue;
            edges.add(new JsonGraph.Edge(u, v, 1 + rng.nextInt(20)));
        }
        JsonGraph g = new JsonGraph(true, n, edges, rng.nextInt(n), "edge");
        return g;
    }

    private JsonGraph randomWithSCCs(int n, int extraEdges, int sccClusters) {
        List<JsonGraph.Edge> edges = new ArrayList<>();
        int base = 0;
        int clusterSize = Math.max(2, n / Math.max(1, sccClusters));
        for (int c=0; c < sccClusters && base < n; c++) {
            int sz = Math.min(clusterSize, n - base);
            for (int i = 0; i < sz; i++) {
                int u = base + i;
                int v = base + ((i+1)%sz);
                edges.add(new JsonGraph.Edge(u,v,1 + rng.nextInt(10)));
            }
            for (int i = 0; i < sz && rng.nextDouble() < 0.5; i++) {
                int u = base + rng.nextInt(sz);
                int v = base + rng.nextInt(sz);
                if (u != v) edges.add(new JsonGraph.Edge(u,v,1 + rng.nextInt(10)));
            }
            base += sz;
        }
        for (int i = 0; i < extraEdges; i++) {
            int u = rng.nextInt(n);
            int v = rng.nextInt(n);
            edges.add(new JsonGraph.Edge(u, v, 1 + rng.nextInt(20)));
        }
        JsonGraph g = new JsonGraph(true, n, edges, rng.nextInt(Math.max(1,n)), "edge");
        return g;
    }

    public static void main(String[] args) throws Exception {
        DataGenerator dg = new DataGenerator();
        dg.generateAll();
        System.out.println("Wrote datasets to ./data/");
    }
}
