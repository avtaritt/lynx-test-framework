package io.github.avtaritt.lynx.guard;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

public final class FeatureScanner {

    private static final Pattern VALUE = Pattern.compile(
            "\"[^\"]*\"|'[^']*'|(?<![\\w<{.])-?\\d+(?:\\.\\d+)?(?![\\w>}])");
    private static final Pattern STEP = Pattern.compile("^(Given|When|Then|And|But|\\*)\\s+(.*)$");
    private static final Set<String> DISABLING = Set.of("@wip", "@ignore", "@disabled", "@skip");
    private static final List<String> SCENARIO_KEYWORDS = List.of("Scenario Outline:", "Scenario Template:",
            "Scenario:", "Example:");
    private static final List<String> PRESENCE_WORDS = List.of(" is present", " exists", " is visible",
            " is displayed", " is shown", " is not empty", " appears", " is successful", " succeeds",
            " is not null", " is returned");
    private static final List<String> PARTIAL_WORDS = List.of(" contains", " contain ", " includes", " include ",
            " starts with", " ends with", " matches", " at least", " at most", " more than", " less than",
            " fewer than", " between", " within", " below", " above");

    public List<TestUnit> scan(String file, String text) {
        return new Parse(file).run(text);
    }

    static Strength stepStrength(String text) {
        String lower = " " + text.toLowerCase(Locale.ROOT) + " ";
        if (PRESENCE_WORDS.stream().anyMatch(lower::contains)) {
            return Strength.PRESENCE;
        }
        if (PARTIAL_WORDS.stream().anyMatch(lower::contains)) {
            return Strength.PARTIAL;
        }
        return Strength.EXACT;
    }

    private static final class Parse {
        private final String file;
        private final List<TestUnit> units = new ArrayList<>();
        private final Map<String, Integer> names = new HashMap<>();
        private String feature;
        private Set<String> featureTags = new TreeSet<>();
        private Set<String> ruleTags = new TreeSet<>();
        private Set<String> pending = new TreeSet<>();
        private Draft current;
        private Step step;
        private boolean inExamples;
        private String lastKeyword = "";

        Parse(String file) {
            this.file = file;
            this.feature = file;
        }

        List<TestUnit> run(String text) {
            String[] lines = text.split("\\R", -1);
            String fence = null;
            for (int index = 0; index < lines.length; index++) {
                String line = lines[index].strip();
                int number = index + 1;
                if (fence != null) {
                    if (line.startsWith(fence)) {
                        fence = null;
                    } else if (step != null) {
                        step.values.add(line);
                    }
                    continue;
                }
                if (line.startsWith("\"\"\"") || line.startsWith("```")) {
                    fence = line.substring(0, 3);
                    continue;
                }
                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }
                if (line.startsWith("@")) {
                    readTags(line);
                } else if (line.startsWith("|")) {
                    readRow(line);
                } else if (line.startsWith("Feature:")) {
                    feature = title(line);
                    featureTags = take();
                } else if (line.startsWith("Rule:")) {
                    close();
                    ruleTags = take();
                } else if (line.startsWith("Background:")) {
                    open(TestUnit.Kind.BACKGROUND, "Background", number);
                } else if (SCENARIO_KEYWORDS.stream().anyMatch(line::startsWith)) {
                    open(TestUnit.Kind.SCENARIO, title(line), number);
                } else if (line.startsWith("Examples:") || line.startsWith("Scenarios:")) {
                    finishStep();
                    inExamples = true;
                    pending.clear();
                } else {
                    readStep(line, number);
                }
            }
            close();
            return units;
        }

        private void readTags(String line) {
            for (String token : line.split("\\s+")) {
                if (token.startsWith("#")) {
                    return;
                }
                if (token.startsWith("@")) {
                    pending.add(token);
                }
            }
        }

        private void readRow(String line) {
            String row = row(line);
            if (inExamples && current != null) {
                current.examples.add(row);
            } else if (step != null) {
                step.values.add(row);
            }
        }

        private void readStep(String line, int number) {
            Matcher matcher = STEP.matcher(line);
            if (!matcher.matches()) {
                return;
            }
            finishStep();
            inExamples = false;
            String keyword = matcher.group(1);
            if (keyword.equals("Given") || keyword.equals("When") || keyword.equals("Then")) {
                lastKeyword = keyword;
            }
            if (current != null && lastKeyword.equals("Then")) {
                step = new Step(matcher.group(2).strip(), number);
            }
        }

        private void open(TestUnit.Kind kind, String title, int number) {
            close();
            String name = feature + " / " + title;
            int seen = names.merge(name, 1, Integer::sum);
            if (seen > 1) {
                name = name + " (" + seen + ")";
            }
            Set<String> markers = new TreeSet<>();
            for (Set<String> tags : List.of(featureTags, ruleTags, take())) {
                tags.stream().filter(tag -> DISABLING.contains(tag.toLowerCase(Locale.ROOT))).forEach(markers::add);
            }
            current = new Draft(kind, name, number, markers);
            inExamples = false;
            lastKeyword = "";
        }

        private void finishStep() {
            if (step != null && current != null) {
                current.checks.add(step.toCheck());
            }
            step = null;
        }

        private void close() {
            finishStep();
            if (current != null) {
                units.add(new TestUnit(current.kind, file, current.name, current.line, current.markers,
                        current.checks, current.examples));
            }
            current = null;
        }

        private Set<String> take() {
            Set<String> taken = pending;
            pending = new TreeSet<>();
            return taken;
        }

        private static String title(String line) {
            return line.substring(line.indexOf(':') + 1).strip();
        }

        private static String row(String line) {
            String inner = line.substring(1, line.endsWith("|") && line.length() > 1 ? line.length() - 1 : line.length());
            return Arrays.stream(inner.split("\\|", -1)).map(String::strip).collect(Collectors.joining(" | "));
        }
    }

    private record Draft(TestUnit.Kind kind, String name, int line, Set<String> markers, List<Check> checks,
                         List<String> examples) {
        Draft(TestUnit.Kind kind, String name, int line, Set<String> markers) {
            this(kind, name, line, markers, new ArrayList<>(), new ArrayList<>());
        }
    }

    private static final class Step {
        private final String text;
        private final int line;
        private final List<String> values = new ArrayList<>();

        Step(String text, int line) {
            this.text = text;
            this.line = line;
        }

        Check toCheck() {
            Matcher matcher = VALUE.matcher(text);
            List<String> found = new ArrayList<>();
            StringBuilder target = new StringBuilder();
            while (matcher.find()) {
                found.add(matcher.group());
                matcher.appendReplacement(target, "{}");
            }
            matcher.appendTail(target);
            found.addAll(values);
            return new Check("Then", target.toString(), String.join(" ; ", found), stepStrength(text), line, "");
        }
    }
}
