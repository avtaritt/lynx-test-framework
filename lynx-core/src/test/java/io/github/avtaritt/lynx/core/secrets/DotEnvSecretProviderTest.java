package io.github.avtaritt.lynx.core.secrets;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class DotEnvSecretProviderTest {

    @Test
    void readsNameValuePairsUsingEnvironmentNames() {
        DotEnvSecretProvider provider = DotEnvSecretProvider.parse(List.of("LYNX_BOOKER_BASEURL=http://localhost:3001"));
        assertThat(provider.find("booker.baseUrl")).contains("http://localhost:3001");
    }

    @Test
    void ignoresCommentsBlankLinesAndMalformedLines() {
        DotEnvSecretProvider provider = DotEnvSecretProvider.parse(List.of(
                "# a comment", "", "   ", "NO_EQUALS_SIGN", "=missing-name", "LYNX_A=1"));
        assertThat(provider.find("a")).contains("1");
        assertThat(provider.find("no.equals.sign")).isEmpty();
    }

    @Test
    void stripsQuotesAndExportPrefix() {
        DotEnvSecretProvider provider = DotEnvSecretProvider.parse(List.of(
                "export LYNX_A=\"double quoted\"", "LYNX_B='single quoted'", "LYNX_C=value # trailing comment"));
        assertThat(provider.find("a")).contains("double quoted");
        assertThat(provider.find("b")).contains("single quoted");
        assertThat(provider.find("c")).contains("value");
    }

    @Test
    void keepsHashInsideQuotedValue() {
        DotEnvSecretProvider provider = DotEnvSecretProvider.parse(List.of("LYNX_A=\"pass #1\""));
        assertThat(provider.find("a")).contains("pass #1");
    }

    @Test
    void missingFileGivesEmptyProvider(@TempDir Path dir) {
        assertThat(DotEnvSecretProvider.load(dir.resolve(".env")).find("a")).isEmpty();
    }

    @Test
    void discoverFindsFileInParentFolder(@TempDir Path root) throws IOException {
        Files.writeString(root.resolve(".env"), "LYNX_A=from-root\n");
        Path module = Files.createDirectories(root.resolve("lynx-core"));

        assertThat(DotEnvSecretProvider.discover(module).find("a")).contains("from-root");
    }
}
