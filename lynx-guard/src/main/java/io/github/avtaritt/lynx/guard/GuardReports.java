package io.github.avtaritt.lynx.guard;

import java.util.List;
import java.util.stream.Collectors;

public final class GuardReports {

    public static final String LABEL = "assertions-reviewed";
    private static final int MAX_ROWS = 100;

    private GuardReports() {
    }

    public static String console(GuardResult result, boolean reviewed) {
        String nl = System.lineSeparator();
        StringBuilder text = new StringBuilder();
        text.append("lynx-guard: ").append(verdict(result, reviewed)).append(nl);
        text.append("  strength ").append(result.base().score()).append(" -> ").append(result.head().score())
                .append(", checks ").append(result.base().checkCount()).append(" -> ")
                .append(result.head().checkCount()).append(nl);
        for (Finding finding : result.findings()) {
            text.append(String.format("  %-12s %s:%d  %s%n", finding.level(), finding.file(), finding.line(),
                    finding.unit()));
            text.append("               ").append(finding.message()).append(nl);
        }
        return text.toString();
    }

    public static String markdown(GuardResult result, boolean reviewed) {
        StringBuilder text = new StringBuilder();
        text.append("## lynx-guard: ").append(verdict(result, reviewed)).append("\n\n");
        text.append("Assertion strength ").append(result.base().score()).append(" -> ")
                .append(result.head().score()).append(", checks ").append(result.base().checkCount())
                .append(" -> ").append(result.head().checkCount()).append(". ")
                .append(result.failures().size()).append(" failed, ")
                .append(result.warnings().size()).append(" to look at, ")
                .append(result.strengthened().size()).append(" strengthened.\n\n");
        if (result.failed()) {
            text.append(reviewed
                    ? "The label `" + LABEL + "` is set, so a reviewer has accepted these changes.\n\n"
                    : "Checks were removed or loosened. If every change below is intended, a reviewer adds the label `"
                    + LABEL + "` and the check passes.\n\n");
        }
        section(text, "Failed", result.failures());
        section(text, "To look at", result.warnings());
        section(text, "Strengthened", result.strengthened());
        if (result.findings().isEmpty()) {
            text.append("No check was removed, loosened or changed.\n");
        }
        return text.toString();
    }

    public static String json(GuardResult result, boolean reviewed) {
        String findings = result.findings().stream()
                .map(finding -> "    {\"level\": " + quote(finding.level().name())
                        + ", \"file\": " + quote(finding.file())
                        + ", \"unit\": " + quote(finding.unit())
                        + ", \"line\": " + finding.line()
                        + ", \"message\": " + quote(finding.message()) + "}")
                .collect(Collectors.joining(",\n"));
        return "{\n"
                + "  \"failed\": " + result.failed() + ",\n"
                + "  \"reviewed\": " + reviewed + ",\n"
                + "  \"baseScore\": " + result.base().score() + ",\n"
                + "  \"headScore\": " + result.head().score() + ",\n"
                + "  \"baseChecks\": " + result.base().checkCount() + ",\n"
                + "  \"headChecks\": " + result.head().checkCount() + ",\n"
                + "  \"findings\": [" + (findings.isEmpty() ? "" : "\n" + findings + "\n  ") + "]\n"
                + "}\n";
    }

    private static String verdict(GuardResult result, boolean reviewed) {
        if (!result.failed()) {
            return "passed";
        }
        return reviewed ? "failures accepted by review" : "failed";
    }

    private static void section(StringBuilder text, String title, List<Finding> findings) {
        if (findings.isEmpty()) {
            return;
        }
        text.append("### ").append(title).append(" (").append(findings.size()).append(")\n\n");
        text.append("| Test | Where | What changed |\n|---|---|---|\n");
        findings.stream().limit(MAX_ROWS).forEach(finding -> text.append("| ").append(cell(finding.unit()))
                .append(" | ").append(cell(finding.file() + ":" + finding.line()))
                .append(" | ").append(cell(finding.message())).append(" |\n"));
        if (findings.size() > MAX_ROWS) {
            text.append("\n").append(findings.size() - MAX_ROWS).append(" more in guard-report.json\n");
        }
        text.append("\n");
    }

    private static String cell(String value) {
        return value.replace("\\", "\\\\").replace("|", "\\|").replaceAll("\\s+", " ")
                .replace("<", "&lt;").replace(">", "&gt;");
    }

    static String quote(String value) {
        StringBuilder text = new StringBuilder("\"");
        for (char c : value.toCharArray()) {
            switch (c) {
                case '"' -> text.append("\\\"");
                case '\\' -> text.append("\\\\");
                case '\n' -> text.append("\\n");
                case '\r' -> text.append("\\r");
                case '\t' -> text.append("\\t");
                default -> {
                    if (c < 0x20) {
                        text.append(String.format("\\u%04x", (int) c));
                    } else {
                        text.append(c);
                    }
                }
            }
        }
        return text.append('"').toString();
    }
}
