package com.ebay.automation.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

/**
 * Page Object for the eBay Search Results Page.
 * Handles search result verification and product selection.
 */
public class SearchResultsPage extends BasePage {

    // Selectors — eBay uses dynamic class names, so we rely on stable attributes
    private static final String RESULTS_HEADING = "h1.srp-controls__count-heading";
    private static final String PRODUCT_LINKS = "a[href*='/itm/']";
    private static final String RESULTS_CONTAINER = ".srp-results, .srp-river-results, .srp-main-content";

    public SearchResultsPage(Page page) {
        super(page);
    }

    /**
     * Check if the search results page is displayed.
     *
     * @return true if the results heading or product links are visible
     */
    public boolean isSearchResultsDisplayed() {
        try {
            // First try the heading
            page.waitForSelector(RESULTS_HEADING, new Page.WaitForSelectorOptions().setTimeout(10000));
            return true;
        } catch (Exception e) {
            // Fallback: check if any product links are present
            try {
                page.waitForSelector(PRODUCT_LINKS, new Page.WaitForSelectorOptions().setTimeout(10000));
                return page.locator(PRODUCT_LINKS).count() > 0;
            } catch (Exception e2) {
                return false;
            }
        }
    }

    /**
     * Get the count of search result items displayed.
     * Uses product links (a[href*='/itm/']) as the reliable selector.
     *
     * @return number of result items
     */
    public int getResultsCount() {
        try {
            page.waitForSelector(PRODUCT_LINKS, new Page.WaitForSelectorOptions().setTimeout(10000));
        } catch (Exception ignored) {
        }
        return page.locator(PRODUCT_LINKS).count();
    }

    /**
     * Click the first product in the search results to open its detail page.
     * Handles the new tab/page that eBay opens.
     *
     * @return a new ProductPage instance
     */
    public ProductPage clickFirstProduct() {
        // Wait for product links to be available
        page.waitForSelector(PRODUCT_LINKS, new Page.WaitForSelectorOptions().setTimeout(15000));

        Locator firstLink = page.locator(PRODUCT_LINKS).first();

        // eBay may open product pages in a new tab
        try {
            Page newPage = page.waitForPopup(() -> {
                firstLink.click();
            });

            if (newPage != null) {
                newPage.waitForLoadState();
                return new ProductPage(newPage);
            }
        } catch (Exception e) {
            // Product opened in same tab
        }

        // Fallback: product opened in same tab
        page.waitForLoadState();
        return new ProductPage(page);
    }
}
