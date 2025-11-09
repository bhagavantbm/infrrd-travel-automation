# Cleartrip Automation (POM) - Infrrd Assignment

This project is a Java + Maven + TestNG + Selenium automation framework built for the Infrrd Trainee QA assignment.
It demonstrates a Page Object Model (POM) structure and automates the following flow on Cleartrip:

1. Open Cleartrip homepage
2. Enter source (From) and destination (To) using autosuggest
3. Select a date in the next month
4. Click Search
5. Identify and print the cheapest and second-cheapest flights (airline name + price text)
6. Open a new tab and navigate to https://www.google.com
7. EXTRA: Sort-and-verify style logic in the test (we sort results locally and print lowest two)

## How to run

Requirements:
- Java 17+
- Maven
- Chrome browser (compatible with ChromeDriver)
- Internet access

Run tests:
```bash
mvn clean test
```

## Notes
- Cleartrip updates their UI occasionally; the selectors in `FlightsPage.java` are generic and include fallbacks,
  but you may need to update locators if something stops working. Look for inputs with placeholders 'From'/'To'
  and datepicker elements.
- If tests fail due to autosuggest/DOM differences, inspect the Cleartrip page and update the locators in
  `src/main/java/com/example/cleartrip/pages/FlightsPage.java`.

## What I included
- `pom.xml`, `testng.xml`
- Page object `FlightsPage`
- `BrowserUtil` to initialize Chrome with WebDriverManager
- Test class `FlowsTest` which implements the required flow
- This README

Good luck — unzip and run, and tell me if you want me to:
- Update selectors to match the exact Cleartrip DOM (I can inspect and update)
- Add reporting (ExtentReports)
- Push directly to a GitHub repo and prepare the submission email
