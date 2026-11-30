package io.github.avtaritt.lynx.examples.runner;

import org.junit.platform.suite.api.ConfigurationParameter;
import org.junit.platform.suite.api.IncludeEngines;
import org.junit.platform.suite.api.SelectPackages;
import org.junit.platform.suite.api.Suite;

@Suite
@IncludeEngines("cucumber")
@SelectPackages("features")
@ConfigurationParameter(key = "cucumber.glue", value = "io.github.avtaritt.lynx.examples,io.github.avtaritt.lynx.bdd")
@ConfigurationParameter(key = "cucumber.plugin",
        value = "io.github.avtaritt.lynx.bdd.LynxBanner, io.qameta.allure.cucumber8jvm.AllureCucumber8Jvm")
@ConfigurationParameter(key = "cucumber.execution.parallel.enabled", value = "true")
@ConfigurationParameter(key = "cucumber.execution.parallel.config.strategy", value = "custom")
@ConfigurationParameter(key = "cucumber.execution.parallel.config.custom.class",
        value = "io.github.avtaritt.lynx.bdd.LynxParallelism")
@ConfigurationParameter(key = "cucumber.publish.quiet", value = "true")
public class RunCucumberIT {
}
