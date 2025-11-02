package util;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;
import java.util.Map;

public class JsonGraph {
    public static class Edge {
        public int u;
        public int v;
        public long w;
        @JsonCreator
        public Edge(@JsonProperty("u") int u,
                    @JsonProperty("v") int v,
                    @JsonProperty("w") long w) {
            this.u = u; this.v = v; this.w = w;
        }
    }

    public boolean directed;
    public int n;
    public List<Edge> edges;
    public Integer source;
    public String weight_model;

    @JsonCreator
    public JsonGraph(@JsonProperty("directed") boolean directed,
                     @JsonProperty("n") int n,
                     @JsonProperty("edges") List<Edge> edges,
                     @JsonProperty("source") Integer source,
                     @JsonProperty("weight_model") String weight_model) {
        this.directed = directed;
        this.n = n;
        this.edges = edges;
        this.source = source;
        this.weight_model = weight_model;
    }

    public JsonGraph() {}
}
