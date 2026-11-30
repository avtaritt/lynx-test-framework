package io.github.avtaritt.lynx.bdd;

import io.cucumber.tagexpressions.Expression;
import io.cucumber.tagexpressions.TagExpressionParser;
import org.junit.platform.engine.FilterResult;
import org.junit.platform.engine.TestDescriptor;
import org.junit.platform.launcher.PostDiscoveryFilter;

import java.util.List;

public class LynxTagFilter implements PostDiscoveryFilter {

    @Override
    public FilterResult apply(TestDescriptor descriptor) {
        String tags = System.getProperty("cucumber.filter.tags", "").strip();
        if (tags.isEmpty() || !descriptor.isTest() || !isCucumberScenario(descriptor)) {
            return FilterResult.included("not filtered by Lynx");
        }
        Expression expression = TagExpressionParser.parse(tags);
        List<String> scenarioTags = descriptor.getTags().stream().map(tag -> "@" + tag.getName()).toList();
        return expression.evaluate(scenarioTags)
                ? FilterResult.included("matches " + tags)
                : FilterResult.excluded("does not match " + tags);
    }

    private static boolean isCucumberScenario(TestDescriptor descriptor) {
        return descriptor.getUniqueId().getSegments().stream()
                .anyMatch(segment -> segment.getType().equals("engine") && segment.getValue().equals("cucumber"));
    }
}
