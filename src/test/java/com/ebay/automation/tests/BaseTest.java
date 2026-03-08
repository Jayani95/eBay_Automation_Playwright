package com.ebay.automation.tests;

import com.ebay.automation.utils.BrowserFactory;
import com.microsoft.playwright.Page;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

/**
 * Base test class providing browser setup and teardown for all test classes.
 */
public class BaseTest {

    protected Page page;
    private BrowserFactory browserFactory;

    @BeforeMethod
    public void setUp() {
        browserFactory = new BrowserFactory();
        page = browserFactory.createPage();
    }

    @AfterMethod
    public void tearDown() {
        if (browserFactory != null) {
            browserFactory.closeBrowser();
        }
    }
}
