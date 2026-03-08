package com.ebay.automation.pages;

import com.ebay.automation.utils.ConfigReader;
import com.microsoft.playwright.Page;

/**
 * Page Object for the eBay Home Page.
 * Handles navigation and product search.
 */
public class HomePage extends BasePage {

    // Selectors
    private static final String SEARCH_INPUT = "#gh-ac";
    private static final String SEARCH_BUTTON = "#gh-search-btn";

    public HomePage(Page page) {
        super(page);
    }

    /**
     * Navigate to the eBay home page.
     *
     * @return this HomePage instance for method chaining
     */
    public HomePage navigateToHomePage() {
        navigateTo(ConfigReader.getInstance().getBaseUrl());
        waitForVisible(SEARCH_INPUT);
        return this;
    }

    /**
     * Search for a product by keyword.
     * Uses both fill + click and keyboard Enter as fallback for reliability.
     *
     * @param keyword the search term to enter
     * @return a new SearchResultsPage instance
     */
    public SearchResultsPage searchProduct(String keyword) {
        page.locator(SEARCH_INPUT).click();
        page.locator(SEARCH_INPUT).fill(keyword);
        page.waitForTimeout(500);

        // Try clicking the search button first
        try {
            page.locator(SEARCH_BUTTON).click(new com.microsoft.playwright.Locator.ClickOptions().setTimeout(5000));
        } catch (Exception e) {
            // Fallback: press Enter key to submit
            page.locator(SEARCH_INPUT).press("Enter");
        }

        page.waitForLoadState();
        return new SearchResultsPage(page);
    }
}
