package io.github.avtaritt.lynx.examples.runner;

import io.github.avtaritt.lynx.bdd.LynxRules;
import org.junit.jupiter.api.Test;

class ArchitectureTest {

    @Test
    void examplesFollowTheLynxRules() {
        LynxRules.check("io.github.avtaritt.lynx.examples");
    }
}
