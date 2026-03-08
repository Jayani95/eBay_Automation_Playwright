package com.ebay.automation.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

import java.util.ArrayList;
import java.util.List;

/**
 * Page Object for the eBay Product Detail Page.
 * Handles product information retrieval and related products verification.
 */
public class ProductPage extends BasePage {

    // Main product selectors
    private static final String PRODUCT_TITLE = "h1.x-item-title__mainTitle span.ux-textspans";
    private static final String PRODUCT_PRICE = ".x-price-primary span.ux-textspans";

    // Related/similar products section — multiple selectors for robustness
    // eBay uses different section headings: "Similar sponsored items",
    // "People who viewed this item also viewed", etc.
    private static final String[] RELATED_SECTION_SELECTORS = {
            "section:has(h2:text-matches('Similar|Related|also viewed', 'i'))",
            "[data-testid='merch-vi-item-cards']",
            ".vi-merch-container",
            ".merch-module"
    };

    // Carousel item selectors for related products
    private static final String[] CARD_SELECTORS = {
            ".carousel__snap-point",
            ".vl-carousel__item",
            ".merch-item",
            "[data-testid='merch-vi-item-card']"
    };

    // Title/price selectors within related product cards
    private static final String[] TITLE_SELECTORS = {
            ".carousel__snap-point span[role='heading']",
            ".carousel__snap-point .s-item__title",
            ".vl-carousel__item span[role='heading']",
            ".merch-item-title",
            "[data-testid='merch-vi-item-title']"
    };

    private static final String[] PRICE_SELECTORS = {
            ".carousel__snap-point .s-item__price",
            ".carousel__snap-point span.BOLD",
            ".vl-carousel__item .s-item__price",
            ".merch-item-price",
            "[data-testid='merch-vi-item-price']"
    };

    public ProductPage(Page page) {
        super(page);
    }

    /**
     * Check if the product detail page has loaded.
     *
     * @return true if the product title is visible
     */
    public boolean isProductPageDisplayed() {
        try {
            page.waitForSelector(PRODUCT_TITLE, new Page.WaitForSelectorOptions().setTimeout(15000));
            return page.locator(PRODUCT_TITLE).first().isVisible();
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Get the product title.
     *
     * @return the main product title text
     */
    public String getProductTitle() {
        return page.locator(PRODUCT_TITLE).first().textContent().trim();
    }

    /**
     * Get the product price.
     *
     * @return the product price text
     */
    public String getProductPrice() {
        try {
            return page.locator(PRODUCT_PRICE).first().textContent().trim();
        } catch (Exception e) {
            return "";
        }
    }

    /**
     * Scroll down to the related/similar products section on the page.
     * Uses incremental scrolling to trigger lazy loading.
     */
    public void scrollToRelatedProducts() {
        // Incremental scroll to trigger lazy loading
        for (int i = 0; i < 5; i++) {
            page.evaluate("window.scrollBy(0, window.innerHeight)");
            page.waitForTimeout(1000);

            // Check if we found the related section
            for (String selector : RELATED_SECTION_SELECTORS) {
                try {
                    Locator section = page.locator(selector).first();
                    if (section.isVisible()) {
                        section.scrollIntoViewIfNeeded();
                        page.waitForTimeout(1000);
                        return;
                    }
                } catch (Exception ignored) {
                }
            }
        }
    }

    /**
     * Check if the related/similar products section is visible on the page.
     *
     * @return true if the section is found
     */
    public boolean isRelatedProductsSectionVisible() {
        scrollToRelatedProducts();

        // Check all known section selectors
        for (String selector : RELATED_SECTION_SELECTORS) {
            try {
                Locator loc = page.locator(selector).first();
                if (loc.isVisible()) {
                    return true;
                }
            } catch (Exception ignored) {
            }
        }

        // Also check using text-based search with getByText
        try {
            Locator heading = page.getByText("Similar sponsored items");
            if (heading.first().isVisible()) {
                return true;
            }
        } catch (Exception ignored) {
        }

        try {
            Locator heading = page.getByText("People who viewed this item also viewed");
            if (heading.first().isVisible()) {
                return true;
            }
        } catch (Exception ignored) {
        }

        // Last resort: check if any carousel items exist
        for (String selector : CARD_SELECTORS) {
            try {
                if (page.locator(selector).count() > 0) {
                    return true;
                }
            } catch (Exception ignored) {
            }
        }

        return false;
    }

    /**
     * Get the list of related product locators.
     *
     * @return Locator representing all related product cards
     */
    public Locator getRelatedProducts() {
        scrollToRelatedProducts();

        for (String selector : CARD_SELECTORS) {
            Locator cards = page.locator(selector);
            if (cards.count() > 0) {
                return cards;
            }
        }

        return page.locator(CARD_SELECTORS[0]);
    }

    /**
     * Get the count of related products (capped at 6).
     *
     * @return number of related product items, max 6
     */
    public int getRelatedProductsCount() {
        Locator products = getRelatedProducts();
        int count = products.count();
        return Math.min(count, 6);
    }

    /**
     * Get the titles of all related products (up to 6).
     *
     * @return list of related product title strings
     */
    public List<String> getRelatedProductTitles() {
        List<String> titles = new ArrayList<>();
        scrollToRelatedProducts();

        for (String selector : TITLE_SELECTORS) {
            Locator titleElements = page.locator(selector);
            int count = titleElements.count();
            if (count > 0) {
                for (int i = 0; i < Math.min(count, 6); i++) {
                    try {
                        String text = titleElements.nth(i).textContent();
                        if (text != null && !text.trim().isEmpty()) {
                            titles.add(text.trim());
                        }
                    } catch (Exception ignored) {
                    }
                }
                if (!titles.isEmpty()) {
                    return titles;
                }
            }
        }

        // Fallback: get text from carousel snap points directly
        Locator cards = getRelatedProducts();
        int cardCount = cards.count();
        for (int i = 0; i < Math.min(cardCount, 6); i++) {
            try {
                String text = cards.nth(i).textContent();
                if (text != null && !text.trim().isEmpty()) {
                    // Take first meaningful line as title
                    String title = text.trim().split("\n")[0].trim();
                    if (!title.isEmpty()) {
                        titles.add(title);
                    }
                }
            } catch (Exception ignored) {
            }
        }

        return titles;
    }

    /**
     * Get the prices of all related products (up to 6).
     *
     * @return list of related product price strings
     */
    public List<String> getRelatedProductPrices() {
        List<String> prices = new ArrayList<>();
        scrollToRelatedProducts();

        for (String selector : PRICE_SELECTORS) {
            Locator priceElements = page.locator(selector);
            int count = priceElements.count();
            if (count > 0) {
                for (int i = 0; i < Math.min(count, 6); i++) {
                    try {
                        String text = priceElements.nth(i).textContent();
                        if (text != null && !text.trim().isEmpty()) {
                            prices.add(text.trim());
                        }
                    } catch (Exception ignored) {
                    }
                }
                if (!prices.isEmpty()) {
                    return prices;
                }
            }
        }

        // Fallback: extract price-like text from carousel items
        Locator cards = getRelatedProducts();
        int cardCount = cards.count();
        for (int i = 0; i < Math.min(cardCount, 6); i++) {
            try {
                String text = cards.nth(i).textContent();
                if (text != null) {
                    // Look for price pattern ($X.XX or US $X.XX)
                    java.util.regex.Matcher matcher = java.util.regex.Pattern
                            .compile("\\$[\\d,.]+")
                            .matcher(text);
                    if (matcher.find()) {
                        prices.add(matcher.group());
                    }
                }
            } catch (Exception ignored) {
            }
        }

        return prices;
    }
}
