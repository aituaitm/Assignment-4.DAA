package graph.dagsp;

import org.junit.jupiter.api.Test;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

public class DAGShortestLongestTest {

    @Test
    public void shortestSimple() {
        List<List<int[]>> adj = Arrays.asList(
                List.of(new int[]{1,2}, new int[]{2,5}),
                List.of(new int[]{2,1}),
                List.of()
        );
        List<Integer> topo = List.of(0,1,2);
        DAGShortestLongest solver = new DAGShortestLongest();
        var res = solver.computeSingleSourceShortest(adj, topo, 0);
        assertEquals(0, res.dist[0]);
        assertEquals(2, res.dist[1]);
        assertEquals(3, res.dist[2]);
    }

    @Test
    public void longestSimple() {
        List<List<int[]>> adj = Arrays.asList(
                List.of(new int[]{1,2}, new int[]{2,4}),
                List.of(new int[]{2,3}),
                List.of()
        );
        List<Integer> topo = List.of(0,1,2);
        DAGShortestLongest solver = new DAGShortestLongest();
        var res = solver.computeLongestPath(adj, topo);
        assertEquals(5, res.dist[2]);
    }
}
