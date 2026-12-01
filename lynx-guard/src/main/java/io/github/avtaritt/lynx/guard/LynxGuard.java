package io.github.avtaritt.lynx.guard;

import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public final class LynxGuard {

    private static final String USAGE = """
            Usage: java -jar lynx-guard.jar --base <folder> [--head <folder>] [--markdown <file>] [--json <file>] [--reviewed]
              --base      checkout of the target branch, for example main
              --head      checkout of the pull request, default is the current folder
              --markdown  write the pull request comment to this file
              --json      write the full findings to this file
              --reviewed  the pull request has the label assertions-reviewed, so failures do not fail the run
            """;

    private LynxGuard() {
    }

    public static void main(String[] args) {
        System.exit(run(args, System.out, System.err));
    }

    static int run(String[] args, PrintStream out, PrintStream err) {
        Path base = null;
        Path head = Path.of(".");
        Path markdown = null;
        Path json = null;
        boolean reviewed = false;
        try {
            for (int i = 0; i < args.length; i++) {
                switch (args[i]) {
                    case "--base" -> base = Path.of(args[++i]);
                    case "--head" -> head = Path.of(args[++i]);
                    case "--markdown" -> markdown = Path.of(args[++i]);
                    case "--json" -> json = Path.of(args[++i]);
                    case "--reviewed" -> reviewed = true;
                    default -> throw new IllegalArgumentException("unknown option " + args[i]);
                }
            }
        } catch (ArrayIndexOutOfBoundsException | IllegalArgumentException e) {
            err.println(e instanceof IllegalArgumentException ? e.getMessage() : "missing value for " + args[args.length - 1]);
            err.print(USAGE);
            return 2;
        }
        if (base == null) {
            err.print(USAGE);
            return 2;
        }
        try {
            GuardScanner scanner = new GuardScanner();
            GuardResult result = GuardDiff.compare(scanner.scan(base), scanner.scan(head));
            out.print(GuardReports.console(result, reviewed));
            if (markdown != null) {
                Files.writeString(markdown, GuardReports.markdown(result, reviewed), StandardCharsets.UTF_8);
            }
            if (json != null) {
                Files.writeString(json, GuardReports.json(result, reviewed), StandardCharsets.UTF_8);
            }
            return result.failed() && !reviewed ? 1 : 0;
        } catch (IOException e) {
            err.println("lynx-guard could not read the folders: " + e.getMessage());
            return 2;
        }
    }
}
