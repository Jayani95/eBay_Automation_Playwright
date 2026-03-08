# eBay Wallet Automation Framework — Playwright with Java

An end-to-end test automation framework built with **Playwright for Java** and **TestNG** using the **Page Object Model (POM)** design pattern. The framework automates the scenario of searching for a wallet on eBay and verifying the related/similar sponsored items (best sellers) displayed on the product detail page.

---

## Table of Contents

- [Prerequisites](#prerequisites)
- [Project Structure](#project-structure)
- [Test Cases](#test-cases)
- [Setup & Installation](#setup--installation)
- [Running Tests](#running-tests)
- [Configuration](#configuration)
- [Framework Features](#framework-features)

---

## Prerequisites

- **Java JDK 8** or higher
- **Apache Maven 3.6+**
- **Git** (for version control)
- Internet connection (to access eBay and download Playwright browsers)

---

## Project Structure

```
eBay_Automation_Playwright/
├── pom.xml                          # Maven project configuration
├── testng.xml                       # TestNG suite configuration
├── README.md                        # Project documentation
├── .gitignore                       # Git ignore rules
└── src/
    ├── main/java/com/ebay/automation/
    │   ├── pages/                   # Page Object Model classes
    │   │   ├── BasePage.java        # Base page with common helpers
    │   │   ├── HomePage.java        # eBay home page actions
    │   │   ├── SearchResultsPage.java # Search results page actions
    │   │   └── ProductPage.java     # Product detail & related products
    │   └── utils/                   # Utility classes
    │       ├── ConfigReader.java    # Configuration properties reader
    │       └── BrowserFactory.java  # Browser creation factory
    └── test/
        ├── java/com/ebay/automation/tests/
        │   ├── BaseTest.java        # Test setup and teardown
        │   └── WalletSearchTest.java # Wallet search test cases
        └── resources/
            └── config.properties    # Test configuration
```

---

## Test Cases

| #  | Test Case                              | Description                                                          |
|----|----------------------------------------|----------------------------------------------------------------------|
| 1  | `testSearchForWallet`                  | Verify searching for "wallet" returns search results                 |
| 2  | `testOpenProductPage`                  | Verify clicking a product opens the product detail page              |
| 3  | `testRelatedProductsSectionIsDisplayed`| Verify the "Similar sponsored items" section is visible              |
| 4  | `testRelatedProductsCountUpToSix`      | Verify at most 6 related products are displayed as best sellers      |
| 5  | `testRelatedProductsHaveTitles`        | Verify each related product has a non-empty title                    |
| 6  | `testRelatedProductsHavePrices`        | Verify each related product has a valid price displayed              |

---

## Setup & Installation

### 1. Clone the Repository

```bash
git clone <repository-url>
cd eBay_Automation_Playwright
```

### 2. Install Dependencies

```bash
mvn clean install -DskipTests
```

### 3. Install Playwright Browsers

Playwright will automatically download the required browser binaries on the first run. You can also install them manually:

```bash
mvn exec:java -e -D exec.mainClass=com.microsoft.playwright.CLI -D exec.args="install"
```

---

## Running Tests

### Run All Tests via Maven

```bash
mvn test
```

### Run Tests with a Specific Browser

Edit `src/test/resources/config.properties` and change the `browser` property:

```properties
browser=chromium   # Options: chromium, firefox, webkit
```

### Run in Headless Mode

```properties
headless=true
```

### Run from IDE

1. Open the project in IntelliJ IDEA or Eclipse
2. Right-click on `testng.xml` → **Run**
3. Or right-click on `WalletSearchTest.java` → **Run as TestNG Test**

---

## Configuration

All test configuration is managed via `src/test/resources/config.properties`:

| Property               | Default                  | Description                           |
|------------------------|--------------------------|---------------------------------------|
| `base.url`             | `https://www.ebay.com`   | eBay base URL                         |
| `browser`              | `chromium`               | Browser engine (chromium/firefox/webkit) |
| `headless`             | `false`                  | Run in headless mode                  |
| `search.keyword`       | `wallet`                 | Product search keyword                |
| `related.products.max` | `6`                      | Maximum expected related products     |

---

## Framework Features

- **Page Object Model (POM)**: Clean separation between test logic and page interactions
- **Playwright**: Modern, fast, and reliable browser automation
- **TestNG**: Powerful test framework with prioritized execution and reporting
- **Config-Driven**: All test parameters externalized in `config.properties`
- **Cross-Browser Support**: Run tests on Chromium, Firefox, or WebKit
- **Automatic Browser Management**: Playwright handles browser binary downloads
- **Detailed Test Reports**: TestNG generates HTML reports in `target/surefire-reports/`
