package com.shieldroute;
import java.util.*;
final class Analyzer {
    static Graph build(List<Finding> findings, Network network, List<Rule> rules, boolean includeReview) {
        Graph graph = new Graph(); Map<String,Rule> byCheck = new HashMap<>();
        for (Rule rule : rules) byCheck.put(rule.check(), rule);
        graph.addNode(network.attacker()); network.targets().forEach(graph::addNode);
        for (List<String> pair : network.reach()) {
            if (pair.size() != 2) throw new IllegalArgumentException("Each reach entry must have two nodes.");
            graph.addEdge(new Edge(pair.get(0), pair.get(1), 1, Integer.MAX_VALUE, "__NETWORK__", "Configured network reachability"));
        }
        for (Finding finding : findings) {
            String status = finding.status().toLowerCase(Locale.ROOT);
            if (!status.equals("fail") && !(includeReview && status.equals("needs_review"))) continue;
            Rule rule = byCheck.get(finding.check());
            if (rule == null) throw new IllegalArgumentException("No rule defined for finding: " + finding.check());
            String fromHost = host(rule.from()), toHost = host(rule.to());
            if (!finding.host().equals(fromHost) && !finding.host().equals(toHost))
                throw new IllegalArgumentException("Finding host does not match rule endpoints: " + rule.check());
            graph.addEdge(new Edge(rule.from(), rule.to(), rule.difficulty(), rule.effort(), rule.check(), rule.why()));
        }
        return graph;
    }
    private static String host(String state) {
        int split = state.indexOf(':');
        if (split < 1 || split == state.length()-1) throw new IllegalArgumentException("Endpoint must be host:privilege: " + state);
        return state.substring(0, split);
    }
    static FixPlan cheapestCheckSet(Graph graph, String start, Set<String> targets, int maxChecks) {
        List<String> checks = graph.edges().stream().map(Edge::check)
                .filter(c -> !c.equals("__NETWORK__")).distinct().sorted().toList();
        Map<String,Integer> costs = new HashMap<>();
        for (Edge edge : graph.edges()) if (!edge.check().equals("__NETWORK__"))
            costs.merge(edge.check(), edge.effort(), Math::min);
        if (checks.size() > maxChecks) return greedy(graph, start, targets, costs);
        int best = Integer.MAX_VALUE; List<String> chosen = List.of();
        long combinations = 1L << checks.size();
        for (long mask=0; mask<combinations; mask++) {
            int cost=0; Set<String> removed=new HashSet<>();
            for (int i=0;i<checks.size();i++) if ((mask & (1L<<i)) != 0) {
                removed.add(checks.get(i)); cost += costs.get(checks.get(i));
            }
            if (cost < best && !graph.reachable(start, targets, removed)) {
                best=cost; chosen=new ArrayList<>(removed);
            }
        }
        return best == Integer.MAX_VALUE ? new FixPlan(List.of(),-1,true,"exact subset search: no feasible cut")
                : new FixPlan(chosen,best,true,"exact subset search");
    }
    private static FixPlan greedy(Graph graph,String start,Set<String>targets,Map<String,Integer>costs) {
        Set<String> removed=new LinkedHashSet<>(); int total=0;
        while (graph.reachable(start,targets,removed)) {
            PathResult path=graph.easiestPath(start,targets); if(path==null) break;
            String pick=path.edges().stream().map(Edge::check)
                    .filter(c -> !c.equals("__NETWORK__") && !removed.contains(c))
                    .min(Comparator.comparingInt(costs::get)).orElse(null);
            if(pick==null) return new FixPlan(List.copyOf(removed),-1,false,"greedy: unfixable route remains");
            removed.add(pick); total+=costs.get(pick);
        }
        return new FixPlan(List.copyOf(removed),total,false,"greedy approximation (>20 checks)");
    }
}
