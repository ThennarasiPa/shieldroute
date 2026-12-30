# ShieldRoute
### Security Compliance & Graph-Based Attack Path Prioritization

ShieldRoute is a Java 21 command-line prototype that analyzes supplied security-compliance findings, a manually described network, and analyst-authored transition rules. It reports target reachability, the least-difficulty modeled route, and a low-effort set of failed checks to remediate.

> **Scope:** ShieldRoute analyzes supplied data. It does not scan, exploit, or attack systems.

## Features
- JSON findings and YAML network/rule inputs.
- Directed graph with `host:privilege` states.
- Breadth-First Search (BFS) for reachability.
- Dijkstra's algorithm with a priority queue for the easiest route.
- Exact subset search for minimum-effort remediation (up to 20 distinct failed checks).
- Greedy approximation above 20 checks, clearly marked non-optimal.
- Optional inclusion of `needs_review` findings.
- JSON analysis report and JUnit tests.

## Requirements
- Java 21+
- Maven 3.9+

## Run
From the repository root:

```powershell
mvn clean test
mvn exec:java "-Dexec.args=analyze --results examples/results.json --network examples/network.yaml --rules rules/rules.yaml"
```

Include uncertain findings as a what-if scenario:

```powershell
mvn exec:java "-Dexec.args=analyze --results examples/results.json --network examples/network.yaml --rules rules/rules.yaml --include-review"
```

Save the report:

```powershell
mvn exec:java "-Dexec.args=analyze --results examples/results.json --network examples/network.yaml --rules rules/rules.yaml" > report.json
```

## Input formats

### Findings JSON
```json
[
  {"check":"DB-ROOT","host":"db","status":"fail"},
  {"check":"SUDO","host":"web","status":"needs_review"}
]
```
Statuses: `pass`, `fail`, `needs_review`. Failed findings create transition edges. Passed findings create no edge. `needs_review` is excluded unless `--include-review` is supplied.

### Network YAML
```yaml
attacker: internet
targets: [db:root]
reach:
  - [internet, web:user]
  - [web:user, db:user]
```
Each `reach` pair is a directed connectivity edge. Rule endpoints use `host:privilege` states.

### Rules YAML
```yaml
- check: DB-ROOT
  from: web:user
  to: db:root
  difficulty: 3
  effort: 1
  why: Describe the modeled transition.
```
`difficulty` must be 1–5. `effort` is a positive relative remediation cost, not a time estimate. Every included failed finding needs a matching rule.

## Algorithms
| Task | Algorithm | Complexity |
|---|---|---|
| Reachability | BFS | O(V + E) |
| Easiest route | Dijkstra + priority queue | O((V + E) log V) |
| Remediation set | Subset enumeration + BFS | O(2^k (V + E)) |

A check ID is counted once even if it creates multiple edges. For more than 20 distinct checks, the greedy approximation is used and `optimal` is `false`.

## Output
The JSON report includes `targetReachable`, `easiestPath`, `recommendedFixes`, `totalEffort`, `fixMethod`, and `optimal`. A `totalEffort` of `-1` means no feasible remediation cut was found under the supplied model.

## Project structure
```text
shieldroute/
├── src/main/java/com/shieldroute/
│   ├── Main.java
│   ├── Models.java
│   ├── Graph.java
│   ├── Analyzer.java
│   └── Loader.java
├── src/test/java/com/shieldroute/GraphTest.java
├── rules/rules.yaml
├── examples/
├── docs/architecture.md
├── .github/workflows/ci.yml
├── pom.xml
└── README.md
```

## Limitations and safe use
- Use synthetic/lab data or information from systems you are authorized to assess.
- Network topology and transition rules are manually supplied and require analyst review.
- The model does not represent transitions requiring multiple simultaneous footholds.
- Difficulty and effort values are illustrative and should be calibrated.
- This is prioritization support, not proof of exploitability or compliance.

## License
MIT
