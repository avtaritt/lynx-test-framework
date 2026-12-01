package io.github.avtaritt.lynx.ui;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.function.Function;

final class FingerprintMatcher {

    static final double THRESHOLD = 0.7;
    static final double MARGIN = 0.1;

    private record Feature(double weight, Function<Fingerprint, String> value, boolean tokens) {
    }

    private static final List<Feature> FEATURES = List.of(
            new Feature(3, Fingerprint::id, false),
            new Feature(3, Fingerprint::testId, false),
            new Feature(2, Fingerprint::name, false),
            new Feature(2, Fingerprint::ariaLabel, false),
            new Feature(2, Fingerprint::placeholder, false),
            new Feature(2, Fingerprint::label, false),
            new Feature(2, Fingerprint::text, false),
            new Feature(1.5, Fingerprint::href, false),
            new Feature(1.5, Fingerprint::classes, true),
            new Feature(1, Fingerprint::effectiveType, false),
            new Feature(1, Fingerprint::title, false),
            new Feature(1, Fingerprint::role, false),
            new Feature(0.5, Fingerprint::parent, false));

    private FingerprintMatcher() {
    }

    static double score(Fingerprint stored, Fingerprint candidate) {
        if (!stored.tag().equalsIgnoreCase(candidate.tag())) {
            return 0;
        }
        double total = 0;
        double matched = 0;
        for (Feature feature : FEATURES) {
            String expected = feature.value().apply(stored);
            if (expected.isEmpty()) {
                continue;
            }
            String actual = feature.value().apply(candidate);
            total += feature.weight();
            matched += feature.weight() * (feature.tokens() ? tokenOverlap(expected, actual) : similarity(expected, actual));
        }
        return total == 0 ? 0 : matched / total;
    }

    static double similarity(String first, String second) {
        String a = first.toLowerCase(Locale.ROOT);
        String b = second.toLowerCase(Locale.ROOT);
        if (a.equals(b)) {
            return 1;
        }
        if (a.length() < 2 || b.length() < 2) {
            return 0;
        }
        List<String> pairsA = bigrams(a);
        List<String> pairsB = bigrams(b);
        int common = 0;
        List<String> remaining = new ArrayList<>(pairsB);
        for (String pair : pairsA) {
            if (remaining.remove(pair)) {
                common++;
            }
        }
        return 2.0 * common / (pairsA.size() + pairsB.size());
    }

    static double tokenOverlap(String first, String second) {
        Set<String> a = new HashSet<>(Arrays.asList(first.toLowerCase(Locale.ROOT).split("\\s+")));
        Set<String> b = new HashSet<>(Arrays.asList(second.toLowerCase(Locale.ROOT).split("\\s+")));
        b.remove("");
        Set<String> union = new HashSet<>(a);
        union.addAll(b);
        a.retainAll(b);
        return union.isEmpty() ? 0 : (double) a.size() / union.size();
    }

    private static List<String> bigrams(String text) {
        List<String> pairs = new ArrayList<>();
        for (int i = 0; i < text.length() - 1; i++) {
            pairs.add(text.substring(i, i + 2));
        }
        return pairs;
    }
}
