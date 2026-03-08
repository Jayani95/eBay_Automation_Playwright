package com.ebay.automation.pages;

import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.WaitForSelectorState;

/**
 * Base page class providing common helper methods for all page objects.
 */
public class BasePage {

    protected Page page;

    public BasePage(Page page) {
        this.page = page;
    }

    /**
     * Navigate to the given URL.
     */
    protected void navigateTo(String url) {
        page.navigate(url);
        page.waitForLoadState();
    }

    /**
     * Wait for an element to be visible.
     */
    protected void waitForVisible(String selector) {
        page.waitForSelector(selector, new Page.WaitForSelectorOptions()
                .setState(WaitForSelectorState.VISIBLE)
                .setTimeout(15000));
    }

    /**
     * Scroll the page to bring the specified element into view.
     */
    protected void scrollToElement(String selector) {
        page.locator(selector).first().scrollIntoViewIfNeeded();
    }

    /**
     * Get text content of an element.
     */
    protected String getTextContent(String selector) {
        return page.locator(selector).first().textContent();
    }

    /**
     * Check if an element is visible.
     */
    protected boolean isElementVisible(String selector) {
        return page.locator(selector).first().isVisible();
    }
}
