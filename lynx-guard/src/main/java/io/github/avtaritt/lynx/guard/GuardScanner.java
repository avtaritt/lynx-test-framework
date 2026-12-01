package io.github.avtaritt.lynx.guard;

import java.io.IOException;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;

public final class GuardScanner {

    private static final Set<String> SKIPPED_FOLDERS = Set.of("target", ".git", ".idea", ".tools", ".mvn",
            "node_modules", "allure-report", ".allure-history");

    private final JavaScanner java = new JavaScanner();
    private final FeatureScanner features = new FeatureScanner();

    public Snapshot scan(Path root) throws IOException {
        Path base = root.toAbsolutePath().normalize();
        List<Path> files = new ArrayList<>();
        Files.walkFileTree(base, new SimpleFileVisitor<>() {
            @Override
            public FileVisitResult preVisitDirectory(Path dir, BasicFileAttributes attrs) {
                boolean skipped = !dir.equals(base) && SKIPPED_FOLDERS.contains(dir.getFileName().toString());
                return skipped ? FileVisitResult.SKIP_SUBTREE : FileVisitResult.CONTINUE;
            }

            @Override
            public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) {
                if (isTestSource(relative(base, file))) {
                    files.add(file);
                }
                return FileVisitResult.CONTINUE;
            }

            @Override
            public FileVisitResult visitFileFailed(Path file, IOException exc) {
                return FileVisitResult.CONTINUE;
            }
        });
        files.sort(Comparator.comparing((Path file) -> relative(base, file)));

        List<TestUnit> units = new ArrayList<>();
        List<String> problems = new ArrayList<>();
        for (Path file : files) {
            String name = relative(base, file);
            String text;
            try {
                text = Files.readString(file, StandardCharsets.UTF_8);
            } catch (CharacterCodingException e) {
                problems.add(name + ": not UTF-8");
                continue;
            }
            if (name.endsWith(".feature")) {
                units.addAll(features.scan(name, text));
            } else {
                units.addAll(java.scan(name, text, problems));
            }
        }
        return new Snapshot(units, problems);
    }

    public static boolean isTestSource(String relative) {
        if (relative.endsWith(".feature")) {
            return true;
        }
        return relative.endsWith(".java")
                && (relative.startsWith("src/test/java/") || relative.contains("/src/test/java/"));
    }

    private static String relative(Path base, Path file) {
        return base.relativize(file).toString().replace('\\', '/');
    }
}
