package io.github.avtaritt.lynx.ui;

import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class LocatorTest {

    @Test
    void toStringShowsNameAndSelector() {
        assertThat(Locator.id("search", "searchQuery")).hasToString("search [By.id: searchQuery]");
    }

    @Test
    void everyTypeBuildsTheMatchingBy() {
        assertThat(Locator.css("a", ".x").by()).isEqualTo(By.cssSelector(".x"));
        assertThat(Locator.xpath("a", "//x").by()).isEqualTo(By.xpath("//x"));
        assertThat(Locator.name("a", "q").by()).isEqualTo(By.name("q"));
        assertThat(Locator.className("a", "c").by()).isEqualTo(By.className("c"));
        assertThat(Locator.tag("a", "h1").by()).isEqualTo(By.tagName("h1"));
        assertThat(Locator.linkText("a", "Home").by()).isEqualTo(By.linkText("Home"));
        assertThat(Locator.partialLinkText("a", "Ho").by()).isEqualTo(By.partialLinkText("Ho"));
    }

    @Test
    void textLocatorMatchesVisibleText() {
        assertThat(Locator.text("button", "Log in").value()).isEqualTo("//*[normalize-space(text())='Log in']");
    }

    @Test
    void withFillsPlaceholdersAndQuotesXpathText() {
        Locator product = Locator.xpath("product", "//div[.=%s]");

        Locator filled = product.with("Tom's Juice");

        assertThat(filled.value()).isEqualTo("//div[.=\"Tom's Juice\"]");
        assertThat(filled.name()).isEqualTo("product(Tom's Juice)");
        assertThat(Locator.css("row", "tr:nth-child(%s)").with(2).value()).isEqualTo("tr:nth-child(2)");
        assertThat(Locator.xpath("figure", "(//div)[%s]").with(2).value()).isEqualTo("(//div)[2]");
    }

    @Test
    void blankNameIsRejected() {
        assertThatThrownBy(() -> Locator.id(" ", "x"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Locator name must not be blank");
    }
}
