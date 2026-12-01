package io.github.avtaritt.lynx.guard;

import java.util.List;

public record GuardResult(Snapshot base, Snapshot head, List<Finding> findings) {

    public GuardResult {
        findings = List.copyOf(findings);
    }

    public List<Finding> failures() {
        return only(Finding.Level.FAIL);
    }

    public List<Finding> warnings() {
        return only(Finding.Level.WARN);
    }

    public List<Finding> strengthened() {
        return only(Finding.Level.STRENGTHENED);
    }

    public boolean failed() {
        return !failures().isEmpty();
    }

    private List<Finding> only(Finding.Level level) {
        return findings.stream().filter(finding -> finding.level() == level).toList();
    }
}
