package com.shieldroute;
import org.junit.jupiter.api.Test;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.*;
class GraphTest {
    @Test void bfsFindsAndRemovesRoute() {
        Graph graph=new Graph(); graph.addEdge(new Edge("internet","db:root",1,2,"RULE-1","test"));
        assertTrue(graph.reachable("internet",Set.of("db:root"),Set.of()));
        assertFalse(graph.reachable("internet",Set.of("db:root"),Set.of("RULE-1")));
    }
    @Test void dijkstraFindsLowestDifficultyPath() {
        Graph graph=new Graph();
        graph.addEdge(new Edge("s","a",8,1,"A","")); graph.addEdge(new Edge("s","b",2,1,"B",""));
        graph.addEdge(new Edge("b","t",2,1,"C","")); graph.addEdge(new Edge("a","t",1,1,"D",""));
        assertEquals(4,graph.easiestPath("s",Set.of("t")).totalDifficulty());
    }
    @Test void subsetSearchCutsEveryModeledRoute() {
        Graph graph=new Graph();
        graph.addEdge(new Edge("s","a",1,Integer.MAX_VALUE,"__NETWORK__",""));
        graph.addEdge(new Edge("a","t",1,2,"X","")); graph.addEdge(new Edge("s","t",1,3,"Y",""));
        FixPlan plan=Analyzer.cheapestCheckSet(graph,"s",Set.of("t"),20);
        assertEquals(Set.of("X","Y"),Set.copyOf(plan.checks())); assertEquals(5,plan.totalEffort());
    }
}
