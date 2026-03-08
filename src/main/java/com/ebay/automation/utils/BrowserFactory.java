package com.ebay.automation.utils;

import com.microsoft.playwright.*;

/**
 * Factory class for creating Playwright Browser, BrowserContext, and Page
 * instances.
 */
public class BrowserFactory {

    private Playwright playwright;
    private Browser browser;
    private BrowserContext context;
    private Page page;

    /**
     * Initializes Playwright and launches the configured browser.
     *
     * @return a new Page instance ready for testing
     */
    public Page createPage() {
        ConfigReader config = ConfigReader.getInstance();
        String browserType = config.getBrowser().toLowerCase();
        boolean headless = config.isHeadless();

        playwright = Playwright.create();

        BrowserType.LaunchOptions launchOptions = new BrowserType.LaunchOptions()
                .setHeadless(headless)
                .setSlowMo(100);

        switch (browserType) {
            case "firefox":
                browser = playwright.firefox().launch(launchOptions);
                break;
            case "webkit":
                browser = playwright.webkit().launch(launchOptions);
                break;
            case "chromium":
            default:
                browser = playwright.chromium().launch(launchOptions);
                break;
        }

        context = browser.newContext(new Browser.NewContextOptions()
                .setViewportSize(1920, 1080));
        page = context.newPage();

        return page;
    }

    /**
     * Closes the browser, context, and Playwright instance.
     */
    public void closeBrowser() {
        if (page != null) {
            page.close();
        }
        if (context != null) {
            context.close();
        }
        if (browser != null) {
            browser.close();
        }
        if (playwright != null) {
            playwright.close();
        }
    }
}
