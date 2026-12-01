package io.github.avtaritt.lynx.guard;

import com.github.javaparser.JavaParser;
import com.github.javaparser.ParseResult;
import com.github.javaparser.ParserConfiguration;
import com.github.javaparser.Problem;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.Node;
import com.github.javaparser.ast.body.MethodDeclaration;
import com.github.javaparser.ast.body.TypeDeclaration;
import com.github.javaparser.ast.expr.AnnotationExpr;
import com.github.javaparser.ast.expr.ConditionalExpr;
import com.github.javaparser.ast.expr.MethodCallExpr;
import com.github.javaparser.ast.nodeTypes.NodeWithAnnotations;
import com.github.javaparser.ast.stmt.CatchClause;
import com.github.javaparser.ast.stmt.IfStmt;
import com.github.javaparser.ast.stmt.ThrowStmt;
import com.github.javaparser.ast.stmt.TryStmt;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;

public final class JavaScanner {

    private static final Set<String> TEST_ANNOTATIONS = Set.of("Test", "ParameterizedTest", "RepeatedTest",
            "TestFactory", "TestTemplate", "Given", "When", "Then", "And", "But");

    private static final Set<String> SWALLOWED = Set.of("Throwable", "Error", "AssertionError",
            "AssertionFailedError", "ComparisonFailure", "MultipleFailuresError");

    private final JavaParser parser = new JavaParser(new ParserConfiguration()
            .setLanguageLevel(ParserConfiguration.LanguageLevel.BLEEDING_EDGE));

    public List<TestUnit> scan(String file, String source, List<String> problems) {
        ParseResult<CompilationUnit> result = parser.parse(source);
        if (!result.isSuccessful() || result.getResult().isEmpty()) {
            problems.add(file + ": " + result.getProblems().stream().findFirst().map(Problem::getMessage)
                    .orElse("could not be parsed"));
            return List.of();
        }
        List<TestUnit> units = new ArrayList<>();
        for (MethodDeclaration method : result.getResult().get().findAll(MethodDeclaration.class)) {
            List<MethodCallExpr> calls = method.findAll(MethodCallExpr.class).stream()
                    .filter(call -> enclosingMethod(call) == method)
                    .sorted(Comparator.comparingInt((MethodCallExpr call) -> line(call.getName()))
                            .thenComparingInt(call -> column(call.getName())))
                    .toList();
            List<Check> checks = new ArrayList<>();
            for (MethodCallExpr call : calls) {
                CheckCatalog.classify(call).ifPresent(found -> checks.add(toCheck(call, found)));
            }
            Set<String> markers = markers(method);
            if (checks.isEmpty() && markers.isEmpty() && !isTest(method)) {
                continue;
            }
            units.add(new TestUnit(TestUnit.Kind.JAVA_METHOD, file, owner(method) + "#" + signature(method),
                    line(method), markers, checks, List.of()));
        }
        return units;
    }

    private static Check toCheck(MethodCallExpr call, CheckCatalog.Found found) {
        String context = context(call);
        Strength strength = context.isEmpty() ? found.strength() : Strength.CANNOT_FAIL;
        String note = context.isEmpty() ? found.note() : context;
        return new Check(found.method(), found.target(), found.expected(), strength, line(call.getName()), note);
    }

    private static String context(MethodCallExpr call) {
        Node child = call;
        Optional<Node> parent = call.getParentNode();
        while (parent.isPresent() && !(parent.get() instanceof MethodDeclaration)) {
            Node node = parent.get();
            if (node instanceof IfStmt || node instanceof ConditionalExpr) {
                return "runs only when a condition holds";
            }
            if (node instanceof TryStmt tryStmt && child == tryStmt.getTryBlock() && swallowsFailures(tryStmt)) {
                return "failure is caught and ignored";
            }
            child = node;
            parent = node.getParentNode();
        }
        return "";
    }

    private static boolean swallowsFailures(TryStmt tryStmt) {
        for (CatchClause clause : tryStmt.getCatchClauses()) {
            boolean catchesAssertions = false;
            for (String type : clause.getParameter().getType().asString().split("\\|")) {
                if (SWALLOWED.contains(simpleName(type.strip()))) {
                    catchesAssertions = true;
                }
            }
            boolean rethrows = !clause.getBody().findAll(ThrowStmt.class).isEmpty()
                    || clause.getBody().findAll(MethodCallExpr.class).stream()
                    .anyMatch(call -> call.getNameAsString().equals("fail"));
            if (catchesAssertions && !rethrows) {
                return true;
            }
        }
        return false;
    }

    private static MethodDeclaration enclosingMethod(Node node) {
        Optional<Node> parent = node.getParentNode();
        while (parent.isPresent()) {
            if (parent.get() instanceof MethodDeclaration method) {
                return method;
            }
            parent = parent.get().getParentNode();
        }
        return null;
    }

    private static Set<String> markers(MethodDeclaration method) {
        Set<String> markers = new TreeSet<>();
        addMarkers(method, markers);
        Optional<Node> parent = method.getParentNode();
        while (parent.isPresent()) {
            if (parent.get() instanceof NodeWithAnnotations<?> annotated) {
                addMarkers(annotated, markers);
            }
            parent = parent.get().getParentNode();
        }
        return markers;
    }

    private static void addMarkers(NodeWithAnnotations<?> node, Set<String> markers) {
        for (AnnotationExpr annotation : node.getAnnotations()) {
            String name = simpleName(annotation.getNameAsString());
            if (name.equals("Ignore") || name.startsWith("Disabled")) {
                markers.add("@" + name);
            }
        }
    }

    private static boolean isTest(MethodDeclaration method) {
        return method.getAnnotations().stream()
                .map(annotation -> simpleName(annotation.getNameAsString()))
                .anyMatch(TEST_ANNOTATIONS::contains);
    }

    private static String owner(MethodDeclaration method) {
        LinkedList<String> names = new LinkedList<>();
        Optional<Node> parent = method.getParentNode();
        while (parent.isPresent()) {
            if (parent.get() instanceof TypeDeclaration<?> type) {
                names.addFirst(type.getNameAsString());
            }
            parent = parent.get().getParentNode();
        }
        return String.join(".", names);
    }

    private static String signature(MethodDeclaration method) {
        return method.getNameAsString() + "(" + method.getParameters().stream()
                .map(parameter -> parameter.getType().asString())
                .collect(Collectors.joining(",")) + ")";
    }

    private static String simpleName(String name) {
        return name.substring(name.lastIndexOf('.') + 1);
    }

    private static int line(Node node) {
        return node.getBegin().map(position -> position.line).orElse(0);
    }

    private static int column(Node node) {
        return node.getBegin().map(position -> position.column).orElse(0);
    }
}
