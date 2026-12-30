# Architecture
1. Load JSON findings and YAML topology/rules.
2. Build a directed graph whose vertices are host:privilege states.
3. Add network reachability edges and failed-control transition edges.
4. Use BFS for reachability and Dijkstra's algorithm for the least-difficulty route.
5. Enumerate remediation-check subsets and rerun BFS to find a minimum-effort cut (up to 20 checks); use a labeled greedy approximation above that threshold.
6. Emit a JSON report.

All DSA implementations are in Java. The program analyzes supplied data only; it does not scan hosts or execute commands.
