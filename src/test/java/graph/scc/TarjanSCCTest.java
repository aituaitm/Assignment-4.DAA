package graph.scc;

import org.junit.jupiter.api.Test;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

public class TarjanSCCTest {

    @Test
    public void simpleCycleTest() {
        List<List<int[]>> adj = Arrays.asList(
                List.of(new int[]{1,1}),
                List.of(new int[]{2,1}),
                List.of(new int[]{0,1})
        );
        TarjanSCC t = new TarjanSCC(adj);
        SCCResult r = t.computeSCC();
        assertEquals(1, r.components.size());
        assertEquals(3, r.components.get(0).size());
    }

    @Test
    public void twoSCCsTest() {
        List<List<int[]>> adj = Arrays.asList(
                List.of(new int[]{1,1}),
                List.of(new int[]{0,1}),
                List.of(new int[]{3,1}),
                List.of()
        );
        TarjanSCC t = new TarjanSCC(adj);
        SCCResult r = t.computeSCC();
        assertEquals(3, r.components.size());
    }
}
