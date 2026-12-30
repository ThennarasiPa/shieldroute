package com.shieldroute;
import java.util.List;
record Finding(String check, String host, String status) {}
record Rule(String check, String from, String to, int difficulty, int effort, String why) {}
record Network(String attacker, List<String> targets, List<List<String>> reach) {}
record Edge(String from, String to, int difficulty, int effort, String check, String why) {}
record PathResult(List<String> nodes, List<Edge> edges, int totalDifficulty) {}
record FixPlan(List<String> checks, int totalEffort, boolean optimal, String method) {}
