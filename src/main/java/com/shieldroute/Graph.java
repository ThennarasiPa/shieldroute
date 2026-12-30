package com.shieldroute;
import java.util.*;
final class Graph {
    private final Map<String,List<Edge>> adjacency = new LinkedHashMap<>();
    private final List<Edge> edges = new ArrayList<>();
    void addNode(String node) { adjacency.computeIfAbsent(node, k -> new ArrayList<>()); }
    void addEdge(Edge edge) { addNode(edge.from()); addNode(edge.to()); adjacency.get(edge.from()).add(edge); edges.add(edge); }
    List<Edge> outgoing(String node) { return adjacency.getOrDefault(node, List.of()); }
    List<Edge> edges() { return Collections.unmodifiableList(edges); }

    boolean reachable(String start, Set<String> targets, Set<String> removedChecks) {
        Set<String> seen = new HashSet<>(); ArrayDeque<String> queue = new ArrayDeque<>();
        queue.add(start); seen.add(start);
        while (!queue.isEmpty()) {
            String node = queue.remove();
            if (targets.contains(node)) return true;
            for (Edge edge : outgoing(node))
                if (!removedChecks.contains(edge.check()) && seen.add(edge.to())) queue.add(edge.to());
        }
        return false;
    }

    PathResult easiestPath(String start, Set<String> targets) {
        record State(String node, int distance) {}
        Map<String,Integer> distance = new HashMap<>(); Map<String,Edge> previous = new HashMap<>();
        PriorityQueue<State> queue = new PriorityQueue<>(Comparator.comparingInt(State::distance));
        distance.put(start, 0); queue.add(new State(start, 0)); String found = null;
        while (!queue.isEmpty()) {
            State state = queue.poll();
            if (state.distance() != distance.getOrDefault(state.node(), Integer.MAX_VALUE)) continue;
            if (targets.contains(state.node())) { found = state.node(); break; }
            for (Edge edge : outgoing(state.node())) {
                int next = state.distance() + edge.difficulty();
                if (next < distance.getOrDefault(edge.to(), Integer.MAX_VALUE)) {
                    distance.put(edge.to(), next); previous.put(edge.to(), edge);
                    queue.add(new State(edge.to(), next));
                }
            }
        }
        if (found == null) return null;
        List<Edge> pathEdges = new ArrayList<>(); String cursor = found;
        while (!cursor.equals(start)) {
            Edge edge = previous.get(cursor); if (edge == null) return null;
            pathEdges.add(edge); cursor = edge.from();
        }
        Collections.reverse(pathEdges); List<String> nodes = new ArrayList<>(); nodes.add(start);
        for (Edge edge : pathEdges) nodes.add(edge.to());
        return new PathResult(nodes, pathEdges, distance.get(found));
    }
}
