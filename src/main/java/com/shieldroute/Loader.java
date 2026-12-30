package com.shieldroute;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.yaml.snakeyaml.LoaderOptions;
import org.yaml.snakeyaml.Yaml;
import org.yaml.snakeyaml.constructor.SafeConstructor;
import java.io.IOException;
import java.nio.file.*;
import java.util.*;
final class Loader {
    private static final ObjectMapper JSON = new ObjectMapper();
    private static final Yaml YAML = new Yaml(new SafeConstructor(new LoaderOptions()));
    static List<Finding> findings(Path path) throws IOException {
        List<Map<String,Object>> rows=JSON.readValue(path.toFile(),new TypeReference<>(){});
        List<Finding> result=new ArrayList<>();
        for(Map<String,Object> row:rows) result.add(new Finding(req(row,"check"),req(row,"host"),req(row,"status")));
        return result;
    }
    static Network network(Path path) throws IOException {
        Map<?,?> map=asMap(YAML.load(Files.newInputStream(path)));
        List<List<String>> reach=new ArrayList<>(); Object raw=map.get("reach");
        if(raw instanceof List<?> list) for(Object item:list) {
            if(!(item instanceof List<?> pair)||pair.size()!=2) throw new IllegalArgumentException("Each reach entry must contain two nodes.");
            reach.add(List.of(String.valueOf(pair.get(0)),String.valueOf(pair.get(1))));
        }
        return new Network(req(map,"attacker"),strings(map.get("targets")),reach);
    }
    static List<Rule> rules(Path path) throws IOException {
        Object raw=YAML.load(Files.newInputStream(path));
        if(!(raw instanceof List<?> list)) throw new IllegalArgumentException("Rules YAML must be a list.");
        List<Rule> result=new ArrayList<>();
        for(Object item:list) {
            Map<?,?> map=asMap(item); int difficulty=number(map,"difficulty"),effort=number(map,"effort");
            if(difficulty<1||difficulty>5||effort<1) throw new IllegalArgumentException("difficulty must be 1-5 and effort positive.");
            result.add(new Rule(req(map,"check"),req(map,"from"),req(map,"to"),difficulty,effort,req(map,"why")));
        }
        return result;
    }
    private static Map<?,?> asMap(Object value) {
        if(!(value instanceof Map<?,?> map)) throw new IllegalArgumentException("Expected YAML mapping."); return map;
    }
    private static String req(Map<?,?> map,String key) {
        Object value=map.get(key); if(value==null||String.valueOf(value).isBlank()) throw new IllegalArgumentException("Missing field: "+key);
        return String.valueOf(value);
    }
    private static int number(Map<?,?> map,String key) { return Integer.parseInt(req(map,key)); }
    private static List<String> strings(Object value) {
        if(!(value instanceof List<?> list)) throw new IllegalArgumentException("Expected list.");
        return list.stream().map(String::valueOf).toList();
    }
}
