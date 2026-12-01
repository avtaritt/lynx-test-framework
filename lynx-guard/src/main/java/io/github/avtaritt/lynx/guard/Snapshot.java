package io.github.avtaritt.lynx.guard;

import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public record Snapshot(List<TestUnit> units, List<String> problems) {

    public Snapshot {
        units = List.copyOf(units);
        problems = List.copyOf(problems);
    }

    public Map<String, TestUnit> byKey() {
        return units.stream().collect(Collectors.toMap(TestUnit::key, unit -> unit, (first, second) -> first,
                LinkedHashMap::new));
    }

    public int checkCount() {
        return units.stream().mapToInt(unit -> unit.checks().size()).sum();
    }

    public int score() {
        return units.stream().mapToInt(TestUnit::score).sum();
    }

    public Map<Strength, Integer> countByStrength() {
        Map<Strength, Integer> counts = new EnumMap<>(Strength.class);
        for (Strength strength : Strength.values()) {
            counts.put(strength, 0);
        }
        units.forEach(unit -> unit.checks().forEach(check -> counts.merge(check.strength(), 1, Integer::sum)));
        return counts;
    }

    public String summary() {
        StringBuilder text = new StringBuilder()
                .append(units.size()).append(" tests, ")
                .append(checkCount()).append(" checks, strength ")
                .append(score());
        countByStrength().forEach((strength, count) ->
                text.append(System.lineSeparator()).append("  ").append(strength.score()).append(" ")
                        .append(strength.label()).append(": ").append(count));
        return text.toString();
    }
}
