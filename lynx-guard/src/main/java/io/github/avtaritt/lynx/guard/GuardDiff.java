package io.github.avtaritt.lynx.guard;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeSet;
import java.util.function.BiPredicate;

public final class GuardDiff {

    private static final int MAX_VALUE = 80;

    private final List<Finding> findings = new ArrayList<>();

    private GuardDiff() {
    }

    public static GuardResult compare(Snapshot base, Snapshot head) {
        GuardDiff diff = new GuardDiff();
        diff.run(base, head);
        return new GuardResult(base, head, diff.findings);
    }

    private void run(Snapshot base, Snapshot head) {
        Map<String, TestUnit> before = base.byKey();
        Map<String, TestUnit> after = head.byKey();
        before.forEach((key, unit) -> {
            TestUnit changed = after.get(key);
            if (changed == null) {
                removedUnit(unit);
            } else {
                compareUnit(unit, changed);
            }
        });
        after.forEach((key, unit) -> {
            if (!before.containsKey(key)) {
                addedUnit(unit);
            }
        });
        head.problems().forEach(problem ->
                findings.add(new Finding(Finding.Level.WARN, "", "", 0, "could not be read: " + problem)));
    }

    private void removedUnit(TestUnit unit) {
        if (unit.checks().isEmpty()) {
            return;
        }
        add(Finding.Level.FAIL, unit, unit.line(), "test removed together with its " + unit.checks().size()
                + " check" + (unit.checks().size() == 1 ? "" : "s")
                + ". If it was only renamed or moved, a reviewer can confirm that with the label.");
    }

    private void addedUnit(TestUnit unit) {
        if (unit.disabled()) {
            add(Finding.Level.WARN, unit, unit.line(), "new test is skipped with " + String.join(", ", unit.markers()));
        }
        unit.checks().forEach(check -> addedCheck(unit, check));
    }

    private void compareUnit(TestUnit before, TestUnit after) {
        Set<String> newMarkers = new TreeSet<>(after.markers());
        newMarkers.removeAll(before.markers());
        if (!newMarkers.isEmpty()) {
            add(Finding.Level.FAIL, after, after.line(), "test is now skipped with " + String.join(", ", newMarkers));
        }

        List<Check> remainingBefore = new ArrayList<>(before.checks());
        List<Check> remainingAfter = new ArrayList<>(after.checks());
        List<BiPredicate<Check, Check>> passes = List.of(
                (old, now) -> old.target().equals(now.target()) && old.method().equals(now.method())
                        && old.expected().equals(now.expected()),
                (old, now) -> old.target().equals(now.target()) && old.method().equals(now.method()),
                (old, now) -> old.target().equals(now.target()));
        for (BiPredicate<Check, Check> pass : passes) {
            for (Check old : List.copyOf(remainingBefore)) {
                remainingAfter.stream().filter(now -> pass.test(old, now)).findFirst().ifPresent(now -> {
                    remainingBefore.remove(old);
                    remainingAfter.remove(now);
                    compareCheck(after, old, now);
                });
            }
        }
        remainingBefore.forEach(old -> add(Finding.Level.FAIL, after, old.line(),
                (old.method().equals("Then") ? "Then step removed: " : "check removed: ") + describe(old)));
        remainingAfter.forEach(now -> addedCheck(after, now));

        if (!before.examples().equals(after.examples())) {
            int rowsBefore = Math.max(0, before.examples().size() - 1);
            int rowsAfter = Math.max(0, after.examples().size() - 1);
            add(Finding.Level.WARN, after, after.line(), rowsAfter < rowsBefore
                    ? "examples table shrank from " + rowsBefore + " to " + rowsAfter + " rows"
                    : "example values changed");
        }
    }

    private void compareCheck(TestUnit unit, Check old, Check now) {
        if (old.canFail() && !now.canFail()) {
            add(Finding.Level.FAIL, unit, now.line(), "check can no longer fail (" + now.note() + "): "
                    + describe(now));
        } else if (now.strength().weakerThan(old.strength())) {
            add(Finding.Level.FAIL, unit, now.line(), "check loosened from " + old.strength().label() + " ("
                    + old.method() + ") to " + now.strength().label() + " (" + now.method() + "): " + describe(now));
        } else if (old.strength().weakerThan(now.strength())) {
            add(Finding.Level.STRENGTHENED, unit, now.line(), "check strengthened from " + old.strength().label()
                    + " to " + now.strength().label() + ": " + describe(now));
        } else if (!Objects.equals(old.expected(), now.expected())) {
            add(Finding.Level.WARN, unit, now.line(), "expected value changed from " + shorten(old.expected())
                    + " to " + shorten(now.expected()) + ": " + describe(now));
        }
    }

    private void addedCheck(TestUnit unit, Check check) {
        if (check.canFail()) {
            add(Finding.Level.STRENGTHENED, unit, check.line(), "check added: " + describe(check));
        } else {
            add(Finding.Level.WARN, unit, check.line(), "new check can never fail (" + check.note() + "): "
                    + describe(check));
        }
    }

    static String describe(Check check) {
        if (check.method().equals("Then")) {
            return "Then " + check.target() + (check.expected().isEmpty() ? "" : " [" + shorten(check.expected()) + "]");
        }
        String target = check.target().equals(check.method()) ? "" : " on " + shorten(check.target());
        String expected = check.expected().isEmpty() ? "" : " expecting " + shorten(check.expected());
        return check.method() + target + expected;
    }

    private static String shorten(String value) {
        String flat = value.replaceAll("\\s+", " ").strip();
        if (flat.isEmpty()) {
            return "(nothing)";
        }
        return flat.length() <= MAX_VALUE ? flat : flat.substring(0, MAX_VALUE - 3) + "...";
    }

    private void add(Finding.Level level, TestUnit unit, int line, String message) {
        findings.add(new Finding(level, unit.file(), unit.name(), line, message));
    }
}
