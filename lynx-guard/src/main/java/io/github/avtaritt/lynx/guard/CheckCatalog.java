package io.github.avtaritt.lynx.guard;

import com.github.javaparser.ast.NodeList;
import com.github.javaparser.ast.expr.Expression;
import com.github.javaparser.ast.expr.MethodCallExpr;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

final class CheckCatalog {

    record Found(String method, Strength strength, String target, String expected, String note) {
    }

    private static final String SELF_COMPARE = "compares a value with itself";
    private static final String LITERAL = "checks a literal that never changes";

    private static final Set<String> ASSERTJ_ENTRIES = Set.of("assertThat", "assertThatObject", "assertThatList",
            "assertThatMap", "assertThatCollection", "assertThatIterable", "assertThatThrownBy", "assertThatCode",
            "assertThatExceptionOfType", "then", "thenThrownBy");

    private static final Set<String> EQUALITY = Set.of("isEqualTo", "isSameAs", "isEqualByComparingTo",
            "assertEquals", "assertSame", "assertArrayEquals", "assertIterableEquals");

    private static final Set<String> JUNIT_PAIRS = Set.of("assertEquals", "assertNotEquals", "assertSame",
            "assertNotSame", "assertArrayEquals", "assertIterableEquals", "assertLinesMatch", "assertThrows",
            "assertInstanceOf");

    private static final Set<String> NOT_CHECKS = Set.of("verifySoftChecks", "verifyNoMoreInteractions",
            "verifyNoInteractions");

    private static final Map<String, Strength> ASSERTJ = new HashMap<>();
    private static final Map<String, Strength> JUNIT = new HashMap<>();
    private static final Map<String, Strength> HAMCREST = new HashMap<>();

    static {
        put(ASSERTJ, Strength.WHOLE, "isEqualToComparingFieldByField", "isEqualToComparingFieldByFieldRecursively");
        put(ASSERTJ, Strength.EXACT, "isEqualTo", "isEqualToIgnoringCase", "isEqualToIgnoringWhitespace",
                "isEqualToNormalizingWhitespace", "isSameAs", "isTrue", "isFalse", "isEmpty", "isZero", "isOne",
                "isBlank", "containsExactly", "containsExactlyInAnyOrder", "containsExactlyElementsOf",
                "containsExactlyInAnyOrderElementsOf", "hasMessage", "isEqualByComparingTo", "hasValue",
                "hasFieldOrPropertyWithValue", "isExactlyInstanceOf");
        put(ASSERTJ, Strength.PARTIAL, "contains", "containsOnly", "containsAll", "containsAnyOf", "containsSequence",
                "containsSubsequence", "containsKey", "containsKeys", "containsEntry", "containsEntries",
                "containsValue", "containsIgnoringCase", "containsPattern", "doesNotContain", "startsWith",
                "endsWith", "matches", "hasSize", "hasSizeGreaterThan", "hasSizeGreaterThanOrEqualTo",
                "hasSizeLessThan", "hasSizeLessThanOrEqualTo", "hasSizeBetween", "hasSameSizeAs", "isBetween",
                "isStrictlyBetween", "isGreaterThan", "isGreaterThanOrEqualTo", "isLessThan", "isLessThanOrEqualTo",
                "isCloseTo", "isPositive", "isNegative", "isNotNegative", "isNotPositive", "isNotZero",
                "isInstanceOf", "isIn", "isNotIn", "isNotEqualTo", "isNotSameAs", "hasMessageContaining",
                "hasMessageStartingWith", "hasMessageEndingWith", "hasCauseInstanceOf", "hasRootCauseInstanceOf",
                "allMatch", "anyMatch", "noneMatch", "allSatisfy", "anySatisfy", "noneSatisfy", "satisfies",
                "isBefore", "isAfter", "isSorted", "isSubsetOf", "hasSameElementsAs");
        put(ASSERTJ, Strength.PRESENCE, "isNotNull", "isNull", "isNotEmpty", "isNotBlank", "isNullOrEmpty",
                "isPresent", "isNotPresent", "doesNotThrowAnyException", "hasFieldOrProperty");

        put(JUNIT, Strength.EXACT, "assertEquals", "assertSame", "assertArrayEquals", "assertIterableEquals",
                "assertTrue", "assertFalse");
        put(JUNIT, Strength.PARTIAL, "assertNotEquals", "assertNotSame", "assertLinesMatch", "assertThrows",
                "assertInstanceOf", "assertTimeout");
        put(JUNIT, Strength.PRESENCE, "assertNull", "assertNotNull", "assertDoesNotThrow");

        put(HAMCREST, Strength.EXACT, "equalTo", "sameInstance", "equalToIgnoringCase", "contains",
                "containsInAnyOrder", "arrayContaining", "empty", "emptyString");
        put(HAMCREST, Strength.PARTIAL, "containsString", "startsWith", "endsWith", "hasItem", "hasItems",
                "hasEntry", "hasKey", "hasValue", "greaterThan", "greaterThanOrEqualTo", "lessThan",
                "lessThanOrEqualTo", "closeTo", "hasSize", "instanceOf", "isA", "matchesPattern", "everyItem",
                "oneOf", "in", "not");
        put(HAMCREST, Strength.PRESENCE, "notNullValue", "nullValue", "emptyOrNullString", "blankOrNullString");
        put(HAMCREST, Strength.CANNOT_FAIL, "anything");
    }

    private CheckCatalog() {
    }

    static Optional<Found> classify(MethodCallExpr call) {
        String name = call.getNameAsString();
        Optional<MethodCallExpr> root = chainRoot(call);
        if (root.isPresent() && ASSERTJ_ENTRIES.contains(root.get().getNameAsString()) && ASSERTJ.containsKey(name)) {
            return Optional.of(assertj(call, root.get(), name));
        }
        if (name.equals("assertThat") && call.getArguments().size() >= 2 && hamcrestScope(call)) {
            return Optional.of(hamcrest(call));
        }
        if (JUNIT.containsKey(name) && junitScope(call)) {
            return Optional.of(junit(call, name));
        }
        if (isLynxCheck(name)) {
            return Optional.of(lynx(call, name));
        }
        return Optional.empty();
    }

    private static Found assertj(MethodCallExpr call, MethodCallExpr root, String name) {
        NodeList<Expression> subject = root.getArguments();
        String target = subject.isEmpty() ? "" : subject.get(0).toString();
        String expected = joined(call.getArguments());
        Strength strength = ASSERTJ.get(name);
        if (name.startsWith("isEqualTo") && chainNames(call).contains("usingRecursiveComparison")) {
            strength = Strength.WHOLE;
        }
        if (EQUALITY.contains(name) && !target.isEmpty() && target.equals(expected)) {
            return new Found(name, Strength.CANNOT_FAIL, target, expected, SELF_COMPARE);
        }
        if ((name.equals("isTrue") && target.equals("true")) || (name.equals("isFalse") && target.equals("false"))) {
            return new Found(name, Strength.CANNOT_FAIL, target, expected, LITERAL);
        }
        if (name.equals("isNotNull") && !subject.isEmpty() && neverNull(subject.get(0))) {
            return new Found(name, Strength.CANNOT_FAIL, target, expected, LITERAL);
        }
        return new Found(name, strength, target, expected, "");
    }

    private static Found hamcrest(MethodCallExpr call) {
        NodeList<Expression> args = call.getArguments();
        Expression matcher = args.get(args.size() - 1);
        String target = args.get(args.size() - 2).toString();
        Strength strength = matcherStrength(matcher);
        String expected = matcher.isMethodCallExpr() ? joined(matcher.asMethodCallExpr().getArguments())
                : matcher.toString();
        if (strength == Strength.EXACT && target.equals(expected)) {
            return new Found("assertThat", Strength.CANNOT_FAIL, target, expected, SELF_COMPARE);
        }
        return new Found("assertThat", strength, target, expected, "");
    }

    private static Strength matcherStrength(Expression matcher) {
        if (!matcher.isMethodCallExpr()) {
            return Strength.EXACT;
        }
        MethodCallExpr call = matcher.asMethodCallExpr();
        String name = call.getNameAsString();
        if (name.equals("is")) {
            if (call.getArguments().size() == 1 && call.getArgument(0).isMethodCallExpr()
                    && HAMCREST.containsKey(call.getArgument(0).asMethodCallExpr().getNameAsString())) {
                return matcherStrength(call.getArgument(0));
            }
            return Strength.EXACT;
        }
        return HAMCREST.getOrDefault(name, Strength.PARTIAL);
    }

    private static Found junit(MethodCallExpr call, String name) {
        NodeList<Expression> args = call.getArguments();
        String target;
        String expected;
        if (JUNIT_PAIRS.contains(name)) {
            expected = args.isEmpty() ? "" : args.get(0).toString();
            target = args.size() < 2 ? "" : args.get(1).toString();
        } else {
            target = args.isEmpty() ? "" : args.get(0).toString();
            expected = "";
        }
        if (EQUALITY.contains(name) && !target.isEmpty() && target.equals(expected)) {
            return new Found(name, Strength.CANNOT_FAIL, target, expected, SELF_COMPARE);
        }
        if ((name.equals("assertTrue") && target.equals("true")) || (name.equals("assertFalse") && target.equals("false"))) {
            return new Found(name, Strength.CANNOT_FAIL, target, expected, LITERAL);
        }
        if (name.equals("assertNotNull") && !args.isEmpty() && neverNull(args.get(0))) {
            return new Found(name, Strength.CANNOT_FAIL, target, expected, LITERAL);
        }
        return new Found(name, JUNIT.get(name), target, expected, "");
    }

    private static Found lynx(MethodCallExpr call, String name) {
        NodeList<Expression> args = call.getArguments();
        String target = args.size() >= 2 ? args.get(0).toString() : name;
        String expected = args.isEmpty() ? "" : args.get(args.size() - 1).toString();
        return new Found(name, lynxStrength(name), target, expected, "");
    }

    static boolean isLynxCheck(String name) {
        return name.length() > 6 && name.startsWith("verify") && Character.isUpperCase(name.charAt(6))
                && !NOT_CHECKS.contains(name);
    }

    static Strength lynxStrength(String name) {
        if (name.equals("verifyBodyEquals")) {
            return Strength.WHOLE;
        }
        for (String word : List.of("Present", "Absent", "Visible", "Displayed", "Enabled", "Disabled", "Selected",
                "Exists", "IsSuccess", "IsRedirect", "NotEmpty")) {
            if (name.contains(word)) {
                return Strength.PRESENCE;
            }
        }
        for (String word : List.of("Contains", "Matches", "Below", "Above", "Size", "Between", "StartsWith",
                "EndsWith")) {
            if (name.contains(word)) {
                return Strength.PARTIAL;
            }
        }
        return Strength.EXACT;
    }

    private static Optional<MethodCallExpr> chainRoot(MethodCallExpr call) {
        Expression scope = call.getScope().orElse(null);
        MethodCallExpr root = null;
        while (scope != null && scope.isMethodCallExpr()) {
            root = scope.asMethodCallExpr();
            scope = root.getScope().orElse(null);
        }
        return Optional.ofNullable(root);
    }

    private static List<String> chainNames(MethodCallExpr call) {
        List<String> names = new ArrayList<>();
        Expression scope = call.getScope().orElse(null);
        while (scope != null && scope.isMethodCallExpr()) {
            names.add(scope.asMethodCallExpr().getNameAsString());
            scope = scope.asMethodCallExpr().getScope().orElse(null);
        }
        return names;
    }

    private static boolean junitScope(MethodCallExpr call) {
        return call.getScope().map(scope -> {
            String text = scope.toString();
            return text.endsWith("Assertions") || text.endsWith("Assert");
        }).orElse(true);
    }

    private static boolean hamcrestScope(MethodCallExpr call) {
        return call.getScope().map(scope -> {
            String text = scope.toString();
            return text.endsWith("MatcherAssert") || text.endsWith("Assert");
        }).orElse(true);
    }

    private static boolean neverNull(Expression expression) {
        return (expression.isLiteralExpr() && !expression.isNullLiteralExpr()) || expression.isObjectCreationExpr();
    }

    private static String joined(NodeList<Expression> args) {
        return args.stream().map(Expression::toString).collect(Collectors.joining(", "));
    }

    private static void put(Map<String, Strength> map, Strength strength, String... names) {
        for (String name : names) {
            map.put(name, strength);
        }
    }
}
