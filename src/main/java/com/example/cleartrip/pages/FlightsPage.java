package com.example.cleartrip.pages;

import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.*;
import java.util.NoSuchElementException;

public class FlightsPage {
    private WebDriver driver;
    private WebDriverWait wait;

    // Multiple fallback locators for "From" and "To" inputs on Cleartrip
    private By fromInputCandidates = By.xpath("//input[@placeholder='From' or @aria-label='From' or contains(@id,'From') or contains(@name,'from')]");
    private By toInputCandidates = By.xpath("//input[@placeholder='To' or @aria-label='To' or contains(@id,'To') or contains(@name,'to')]");
    private By autosuggestOptions = By.cssSelector("ul[role='listbox'] li, .autoSuggest li, .react-autosuggest__suggestion");
    private By dateInputCandidates = By.xpath("//input[contains(@placeholder,'Depart') or contains(@aria-label,'Depart') or contains(@id,'Depart') or contains(@name,'depart')]");
    private By nextMonthButton = By.cssSelector("button[aria-label='Next Month'], .DayPicker-NavButton--next, .next");
    private By searchButtonCandidates = By.xpath("//button[.//text()[contains(.,'Search')]] | //button[contains(.,'Search')]");
    private By flightResults = By.cssSelector(".result, .flight, .listing, .flightResult, .listingCard");
    private By cookieAcceptButtons = By.xpath("//button[contains(text(),'Accept') or contains(text(),'AGREE') or contains(text(),'Okay') or contains(text(),'OK')]");
    private By closePopupButtons = By.cssSelector("button[aria-label='Close'], .close, .close-btn, .modal-close");

    public FlightsPage(WebDriver driver) {
        this.driver = driver;
        // keep a reasonably long explicit wait
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(30));
        // ensure implicit wait is set (some environments reset it)
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(5));
    }

    // Utility: try to close cookie or modal overlays that block clicks
    private void clearOverlays() {
        try {
            List<WebElement> cookieButtons = driver.findElements(cookieAcceptButtons);
            for (WebElement b : cookieButtons) {
                if (b.isDisplayed()) {
                    try { b.click(); Thread.sleep(300); } catch (Exception ignored) {}
                }
            }
        } catch (Exception ignored) {}

        try {
            List<WebElement> closes = driver.findElements(closePopupButtons);
            for (WebElement c : closes) {
                if (c.isDisplayed()) {
                    try { c.click(); Thread.sleep(300); } catch (Exception ignored) {}
                }
            }
        } catch (Exception ignored) {}
    }

    private WebElement findFirstVisible(By by) {
        List<WebElement> els = driver.findElements(by);
        for (WebElement e : els) {
            if (e.isDisplayed()) return e;
        }
        return null;
    }

    public void enterFrom(String from) {
        clearOverlays();
        // try to find any candidate input
        WebElement el = findFirstVisible(fromInputCandidates);
        if (el == null) {
            // fallback: use a broader xpath
            List<By> fallbacks = List.of(
                    By.xpath("//input[contains(@placeholder,'From') or contains(@aria-label,'From')]"),
                    By.cssSelector("input[placeholder*='From'], input[aria-label*='From']")
            );
            for (By b : fallbacks) {
                el = findFirstVisible(b);
                if (el != null) break;
            }
        }
        if (el == null) {
            throw new NoSuchElementException("Unable to locate From input. Inspect the page and update FlightsPage locators.");
        }

        try {
            wait.until(ExpectedConditions.elementToBeClickable(el));
            el.click();
        } catch (Exception e) {
            // try JS click if normal click fails
            try { ((JavascriptExecutor) driver).executeScript("arguments[0].click();", el); } catch (Exception ignored) {}
        }

        el.clear();
        el.sendKeys(from);

        // wait for autosuggest then click first element
        try {
            wait.until(ExpectedConditions.visibilityOfElementLocated(autosuggestOptions));
            List<WebElement> opts = driver.findElements(autosuggestOptions);
            if (!opts.isEmpty()) {
                for (WebElement opt : opts) {
                    if (opt.isDisplayed()) {
                        try { opt.click(); break; } catch (Exception ignored) {}
                    }
                }
            } else {
                el.sendKeys(Keys.TAB); // fallback
            }
        } catch (TimeoutException te) {
            // autosuggest did not appear; continue
            el.sendKeys(Keys.TAB);
        }
    }

    public void enterTo(String to) {
        clearOverlays();
        WebElement el = findFirstVisible(toInputCandidates);
        if (el == null) {
            List<By> fallbacks = List.of(
                    By.xpath("//input[contains(@placeholder,'To') or contains(@aria-label,'To')]"),
                    By.cssSelector("input[placeholder*='To'], input[aria-label*='To']")
            );
            for (By b : fallbacks) {
                el = findFirstVisible(b);
                if (el != null) break;
            }
        }
        if (el == null) throw new NoSuchElementException("Unable to locate To input. Update FlightsPage locators.");
        try {
            wait.until(ExpectedConditions.elementToBeClickable(el));
            el.click();
        } catch (Exception e) {
            try { ((JavascriptExecutor) driver).executeScript("arguments[0].click();", el); } catch (Exception ignored) {}
        }

        el.clear();
        el.sendKeys(to);

        try {
            wait.until(ExpectedConditions.visibilityOfElementLocated(autosuggestOptions));
            List<WebElement> opts = driver.findElements(autosuggestOptions);
            if (!opts.isEmpty()) {
                for (WebElement opt : opts) {
                    if (opt.isDisplayed()) {
                        try { opt.click(); break; } catch (Exception ignored) {}
                    }
                }
            } else {
                el.sendKeys(Keys.TAB);
            }
        } catch (TimeoutException te) {
            el.sendKeys(Keys.TAB);
        }
    }

    public void selectDateNextMonth(int dayOfMonth) {
        clearOverlays();
        WebElement dateEl = findFirstVisible(dateInputCandidates);
        if (dateEl == null) {
            // try a generic clickable that opens datepicker
            List<By> alt = List.of(By.cssSelector(".datePicker, .datepicker, input[type='date']"));
            for (By b : alt) {
                dateEl = findFirstVisible(b);
                if (dateEl != null) break;
            }
        }
        if (dateEl == null) throw new NoSuchElementException("Date input not found - update locators.");

        try {
            wait.until(ExpectedConditions.elementToBeClickable(dateEl));
            dateEl.click();
        } catch (Exception e) {
            try { ((JavascriptExecutor) driver).executeScript("arguments[0].click();", dateEl); } catch (Exception ignored) {}
        }

        // try to navigate to next month
        try {
            WebElement nextBtn = wait.until(ExpectedConditions.elementToBeClickable(nextMonthButton));
            nextBtn.click();
            Thread.sleep(400); // small wait for calendar to update
        } catch (Exception ignored) {}

        String dayStr = String.valueOf(dayOfMonth);
        By dayLocator = By.xpath("//div[contains(@class,'DayPicker')]//button[normalize-space(text())='" + dayStr + "'] | //td//button[normalize-space(text())='" + dayStr + "']");
        try {
            WebElement dayEl = wait.until(ExpectedConditions.elementToBeClickable(dayLocator));
            dayEl.click();
        } catch (Exception e) {
            // final fallback: type date if input is text/date field (format may require change)
            try {
                dateEl.sendKeys(dayStr);
                dateEl.sendKeys(Keys.ENTER);
            } catch (Exception ex) {
                throw new RuntimeException("Unable to select date in date picker. Inspect calendar markup.");
            }
        }
    }

    public void clickSearch() {
        clearOverlays();
        WebElement btn = findFirstVisible(searchButtonCandidates);
        if (btn == null) {
            List<By> alt = List.of(By.xpath("//button[contains(.,'Search')]"), By.cssSelector("button[type='submit']"));
            for (By b : alt) {
                WebElement e = findFirstVisible(b);
                if (e != null) { btn = e; break; }
            }
        }
        if (btn == null) throw new NoSuchElementException("Search button not found.");
        try {
            wait.until(ExpectedConditions.elementToBeClickable(btn));
            btn.click();
        } catch (Exception e) {
            try { ((JavascriptExecutor) driver).executeScript("arguments[0].click();", btn); } catch (Exception ignored) {}
        }
    }

    public List<Map<String,String>> fetchAllFlights() {
        // wait for something that looks like results
        try {
            wait.until(ExpectedConditions.or(
                    ExpectedConditions.visibilityOfElementLocated(flightResults),
                    ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".results")),
                    ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".listings"))));
        } catch (Exception ignored) {}

        List<WebElement> rows = driver.findElements(flightResults);
        List<Map<String,String>> flights = new ArrayList<>();
        for (WebElement r : rows) {
            try {
                Map<String,String> m = new HashMap<>();
                String airline = "(unknown)";
                String priceText = "(unknown)";
                try {
                    WebElement a = r.findElement(By.xpath(".//*[contains(@class,'airline') or contains(@class,'name') or contains(@class,'carrier')]"));
                    airline = a.getText().trim();
                } catch (Exception ignored) {}
                try {
                    WebElement p = r.findElement(By.xpath(".//*[contains(@class,'price') or contains(@class,'amount') or contains(@class,'rupee') or contains(@class,'fare')]"));
                    priceText = p.getText().trim();
                } catch (Exception ignored) {}

                double price = parsePrice(priceText);
                m.put("airline", airline);
                m.put("priceText", priceText);
                m.put("price", String.valueOf(price));
                flights.add(m);
            } catch (StaleElementReferenceException sere) {
                // ignore
            }
        }
        return flights;
    }

    private double parsePrice(String priceText) {
        if (priceText == null) return Double.MAX_VALUE;
        String digits = priceText.replaceAll("[^0-9.]", "");
        if (digits.isEmpty()) return Double.MAX_VALUE;
        try {
            return Double.parseDouble(digits);
        } catch (NumberFormatException e) {
            return Double.MAX_VALUE;
        }
    }
}
