package graph.topo;

import org.junit.jupiter.api.Test;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

public class TopologicalSorterTest {

    @Test
    public void kahnSimpleDAG() {
        List<List<int[]>> adj = Arrays.asList(
                List.of(new int[]{1,1}),
                List.of(new int[]{2,1}),
                List.of()
        );
        TopologicalSorter ts = new TopologicalSorter();
        List<Integer> order = ts.kahnTopologicalOrder(adj);
        assertEquals(3, order.size());
        assertTrue(order.indexOf(0) < order.indexOf(1));
        assertTrue(order.indexOf(1) < order.indexOf(2));
    }

    @Test
    public void kahnCycleReturnsEmpty() {
        List<List<int[]>> adj = Arrays.asList(
                List.of(new int[]{1,1}),
                List.of(new int[]{0,1})
        );
        TopologicalSorter ts = new TopologicalSorter();
        List<Integer> order = ts.kahnTopologicalOrder(adj);
        assertTrue(order.isEmpty());
    }
}
