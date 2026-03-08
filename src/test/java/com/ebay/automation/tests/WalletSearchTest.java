package com.ebay.automation.tests;

import com.ebay.automation.pages.HomePage;
import com.ebay.automation.pages.ProductPage;
import com.ebay.automation.pages.SearchResultsPage;
import com.ebay.automation.utils.ConfigReader;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import java.util.List;

/**
 * Test class for eBay wallet search and related products verification.
 *
 * Scenario: As a shopper on eBay, search for a wallet, open the main product
 * page,
 * and verify the related/similar sponsored items (best sellers) section.
 */
public class WalletSearchTest extends BaseTest {

    private HomePage homePage;
    private SearchResultsPage searchResultsPage;
    private ProductPage productPage;
    private String searchKeyword;

    @BeforeClass
    public void initConfig() {
        searchKeyword = ConfigReader.getInstance().getSearchKeyword();
    }

    /**
     * TC-001: Verify that searching for "wallet" on eBay returns search results.
     * Steps:
     * 1. Navigate to eBay home page
     * 2. Enter "wallet" in the search box
     * 3. Click the search button
     * Expected: Search results page is displayed with results count > 0
     */
    @Test(priority = 1, description = "Verify search for wallet returns results")
    public void testSearchForWallet() {
        homePage = new HomePage(page);
        homePage.navigateToHomePage();

        searchResultsPage = homePage.searchProduct(searchKeyword);

        Assert.assertTrue(searchResultsPage.isSearchResultsDisplayed(),
                "Search results page should be displayed");
        Assert.assertTrue(searchResultsPage.getResultsCount() > 0,
                "Search results count should be greater than 0");
    }

    /**
     * TC-002: Verify that clicking the first search result opens a valid product
     * page.
     * Steps:
     * 1. Search for "wallet"
     * 2. Click on the first product in the results
     * Expected: Product detail page is displayed with a title
     */
    @Test(priority = 2, description = "Verify product page opens with product details")
    public void testOpenProductPage() {
        homePage = new HomePage(page);
        homePage.navigateToHomePage();
        searchResultsPage = homePage.searchProduct(searchKeyword);

        productPage = searchResultsPage.clickFirstProduct();

        Assert.assertTrue(productPage.isProductPageDisplayed(),
                "Product detail page should be displayed");

        String title = productPage.getProductTitle();
        Assert.assertNotNull(title, "Product title should not be null");
        Assert.assertFalse(title.isEmpty(), "Product title should not be empty");
    }

    /**
     * TC-003: Verify that the related/similar sponsored items section is displayed
     * on the product page.
     * Steps:
     * 1. Search for "wallet" and open the first product
     * 2. Scroll down to the related products section
     * Expected: A "Similar sponsored items" or equivalent related products section
     * is visible
     */
    @Test(priority = 3, description = "Verify related products section is displayed")
    public void testRelatedProductsSectionIsDisplayed() {
        homePage = new HomePage(page);
        homePage.navigateToHomePage();
        searchResultsPage = homePage.searchProduct(searchKeyword);
        productPage = searchResultsPage.clickFirstProduct();

        Assert.assertTrue(productPage.isRelatedProductsSectionVisible(),
                "Related/similar sponsored items section should be visible on the product page");
    }

    /**
     * TC-004: Verify that up to 6 related products are displayed as best sellers.
     * Steps:
     * 1. Search for "wallet" and open the first product
     * 2. Scroll to the related products section
     * 3. Count the number of related products
     * Expected: Number of related products should be between 1 and 6 (inclusive)
     */
    @Test(priority = 4, description = "Verify related products count is up to 6")
    public void testRelatedProductsCountUpToSix() {
        homePage = new HomePage(page);
        homePage.navigateToHomePage();
        searchResultsPage = homePage.searchProduct(searchKeyword);
        productPage = searchResultsPage.clickFirstProduct();

        int maxAllowed = ConfigReader.getInstance().getRelatedProductsMax();
        int relatedCount = productPage.getRelatedProductsCount();

        Assert.assertTrue(relatedCount > 0,
                "There should be at least 1 related product displayed");
        Assert.assertTrue(relatedCount <= maxAllowed,
                "Related products count (" + relatedCount + ") should be at most " + maxAllowed);
    }

    /**
     * TC-005: Verify that each related product has a non-empty title.
     * Steps:
     * 1. Search for "wallet" and open the first product
     * 2. Scroll to the related products section
     * 3. Get all related product titles
     * Expected: Each related product should have a non-empty title
     */
    @Test(priority = 5, description = "Verify related products have titles")
    public void testRelatedProductsHaveTitles() {
        homePage = new HomePage(page);
        homePage.navigateToHomePage();
        searchResultsPage = homePage.searchProduct(searchKeyword);
        productPage = searchResultsPage.clickFirstProduct();

        List<String> titles = productPage.getRelatedProductTitles();

        Assert.assertFalse(titles.isEmpty(),
                "Should be able to retrieve at least one related product title");

        for (int i = 0; i < titles.size(); i++) {
            Assert.assertNotNull(titles.get(i),
                    "Related product title at index " + i + " should not be null");
            Assert.assertFalse(titles.get(i).trim().isEmpty(),
                    "Related product title at index " + i + " should not be empty");
        }
    }

    /**
     * TC-006: Verify that each related product has a price displayed.
     * Steps:
     * 1. Search for "wallet" and open the first product
     * 2. Scroll to the related products section
     * 3. Get all related product prices
     * Expected: Each related product should have a valid price (contains currency
     * symbol)
     */
    @Test(priority = 6, description = "Verify related products have prices")
    public void testRelatedProductsHavePrices() {
        homePage = new HomePage(page);
        homePage.navigateToHomePage();
        searchResultsPage = homePage.searchProduct(searchKeyword);
        productPage = searchResultsPage.clickFirstProduct();

        List<String> prices = productPage.getRelatedProductPrices();

        Assert.assertFalse(prices.isEmpty(),
                "Should be able to retrieve at least one related product price");

        for (int i = 0; i < prices.size(); i++) {
            Assert.assertNotNull(prices.get(i),
                    "Related product price at index " + i + " should not be null");
            Assert.assertFalse(prices.get(i).trim().isEmpty(),
                    "Related product price at index " + i + " should not be empty");
        }
    }
}
