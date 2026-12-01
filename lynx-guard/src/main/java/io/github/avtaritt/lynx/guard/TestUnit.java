package io.github.avtaritt.lynx.guard;

import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

public record TestUnit(Kind kind, String file, String name, int line, Set<String> markers, List<Check> checks,
                       List<String> examples) {

    public enum Kind { JAVA_METHOD, SCENARIO, BACKGROUND }

    public TestUnit {
        markers = Collections.unmodifiableSet(new TreeSet<>(markers));
        checks = List.copyOf(checks);
        examples = List.copyOf(examples);
    }

    public String key() {
        return file + " :: " + name;
    }

    public int score() {
        return checks.stream().mapToInt(check -> check.strength().score()).sum();
    }

    public boolean disabled() {
        return !markers.isEmpty();
    }
}
