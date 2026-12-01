package com.aniket.ui;

import com.aniket.ui.pages.LoginPage;
import com.deque.html.axecore.results.Results;
import com.deque.html.axecore.results.Rule;
import com.deque.html.axecore.selenium.AxeBuilder;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertTrue;

class AccessibilityTest extends BaseUiTest {

    private static final List<String> WCAG_22_AA =
        List.of("wcag2a", "wcag2aa", "wcag21a", "wcag21aa", "wcag22aa");

    @Test
    void loginPageMeetsWcag22AA() {
        assertNoViolations(scan(), "login page");
    }

    @Test
    void productsPageMeetsWcag22AA() {
        new LoginPage(driver).logInAs("standard_user", "secret_sauce").titleText();
        assertNoViolations(scan(), "products page");
    }

    private Results scan() {
        return new AxeBuilder().withTags(WCAG_22_AA).analyze(driver);
    }

    private void assertNoViolations(Results results, String pageName) {
        assertTrue(results.getPasses().size() > 0,
            "axe ran no checks on the " + pageName + ", so the scan did not work");

        String problems = results.getViolations().stream()
            .map(this::describe)
            .collect(Collectors.joining("\n"));

        assertTrue(results.getViolations().isEmpty(),
            "Accessibility problems on the " + pageName + ":\n" + problems);
    }

    private String describe(Rule rule) {
        return "- " + rule.getId() + " (" + rule.getImpact() + "): " + rule.getHelp()
            + " [" + rule.getNodes().size() + " element(s)] " + rule.getHelpUrl();
    }
}