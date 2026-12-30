package com.shieldroute;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import java.nio.file.Path;
import java.util.*;
public class Main {
    public static void main(String[] args) {
        try {
            if(args.length==0 || !args[0].equals("analyze")) { usage(); return; }
            Map<String,String> options=new HashMap<>();
            for(int i=1;i<args.length;i++) {
                String key=args[i];
                if(key.equals("--include-review")) options.put(key,"true");
                else if(key.startsWith("--") && i+1<args.length) options.put(key,args[++i]);
                else throw new IllegalArgumentException("Invalid option: "+key);
            }
            List<Finding> findings=Loader.findings(Path.of(required(options,"--results")));
            Network network=Loader.network(Path.of(required(options,"--network")));
            List<Rule> rules=Loader.rules(Path.of(required(options,"--rules")));
            Graph graph=Analyzer.build(findings,network,rules,options.containsKey("--include-review"));
            Set<String> targets=new HashSet<>(network.targets());
            PathResult path=graph.easiestPath(network.attacker(),targets);
            FixPlan plan=Analyzer.cheapestCheckSet(graph,network.attacker(),targets,20);
            Map<String,Object> report=new LinkedHashMap<>();
            report.put("attacker",network.attacker()); report.put("targets",network.targets());
            report.put("targetReachable",graph.reachable(network.attacker(),targets,Set.of()));
            report.put("easiestPath",path==null?null:Map.of("nodes",path.nodes(),"difficulty",path.totalDifficulty(),
                    "steps",path.edges().stream().map(e->Map.of("check",e.check(),"why",e.why())).toList()));
            report.put("recommendedFixes",plan.checks()); report.put("totalEffort",plan.totalEffort());
            report.put("fixMethod",plan.method()); report.put("optimal",plan.optimal());
            report.put("reviewFindingsIncluded",options.containsKey("--include-review"));
            report.put("limitations",List.of("Topology and rule mappings are manually supplied.",
                    "Multi-foothold dependencies are not modeled.","This is prioritization support, not proof of exploitability."));
            System.out.println(new ObjectMapper().enable(SerializationFeature.INDENT_OUTPUT).writeValueAsString(report));
        } catch(Exception exception) {
            System.err.println("ShieldRoute error: "+exception.getMessage()); System.exit(2);
        }
    }
    private static String required(Map<String,String> options,String key) {
        String value=options.get(key); if(value==null) throw new IllegalArgumentException("Missing "+key); return value;
    }
    private static void usage() {
        System.out.println("mvn exec:java -Dexec.args=\"analyze --results examples/results.json --network examples/network.yaml --rules rules/rules.yaml\"");
    }
}
