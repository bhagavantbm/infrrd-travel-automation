package com.example.cleartrip.tests;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.testng.annotations.*;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

public class FlowsTest {

    private WebDriver driver;

    @BeforeClass
    public void setUp() {
        WebDriverManager.chromedriver().setup();
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--start-maximized");
        driver = new ChromeDriver(options);
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
    }

    @Test
    public void findCheapestFlightsAndOpenGoogle() throws InterruptedException {
        driver.get("https://www.cleartrip.com/flights");
        JavascriptExecutor js = (JavascriptExecutor) driver;
        Thread.sleep(4000); // let the page render completely

        // ==== FROM ====
        WebElement from = driver.findElement(By.xpath("//input[@placeholder='Where from?']"));
        js.executeScript("arguments[0].click();", from);
        from.sendKeys("Bengaluru");
        Thread.sleep(2000);
        from.sendKeys(Keys.ENTER);

        // ==== TO ====
        WebElement to = driver.findElement(By.xpath("//input[@placeholder='Where to?']"));
        js.executeScript("arguments[0].click();", to);
        to.sendKeys("Mumbai");
        Thread.sleep(2000);
        to.sendKeys(Keys.ENTER);

        // ==== DATE ====
        WebElement dateField = driver.findElement(By.xpath("//div[contains(@class,'flex flex-middle flex-between')]/following::input[1]"));
        js.executeScript("arguments[0].click();", dateField);
        Thread.sleep(1500);

        // Move to next month
        try {
            WebElement nextMonthBtn = driver.findElement(By.xpath("//div[contains(@aria-label,'Next Month') or contains(@class,'DayPicker-NavButton--next')]"));
            js.executeScript("arguments[0].click();", nextMonthBtn);
            Thread.sleep(1000);
        } catch (Exception ignored) {}

        // Pick 15th of next month (robust selector)
        Thread.sleep(2000);
        List<WebElement> days = driver.findElements(By.xpath("//div[@class='DayGrid-Day' or contains(@class,'DayPicker-Day')]//div[text()='15']"));
        if (days.isEmpty()) {
            days = driver.findElements(By.xpath("//div[@data-testid='date']//*[text()='15']"));
        }

        if (!days.isEmpty()) {
            js.executeScript("arguments[0].scrollIntoView(true);", days.get(0));
            js.executeScript("arguments[0].click();", days.get(0));
            System.out.println("✅ Picked 15th date successfully!");
        } else {
            System.out.println("❌ Could not find the date element. DOM structure changed again.");
        }

        // ==== SEARCH ====
        Thread.sleep(1000);
        WebElement searchBtn = driver.findElement(By.xpath("//button[contains(.,'Search flights')]"));
        js.executeScript("arguments[0].click();", searchBtn);

        // ==== RESULTS ====
        Thread.sleep(8000); // wait for results to load
        List<WebElement> prices = driver.findElements(By.xpath("//*[contains(text(),'₹')]"));

        if (prices.size() < 2) {
            System.out.println("❌ Not enough flights found or site changed layout.");
        } else {
            List<Double> nums = new ArrayList<>();
            for (WebElement p : prices) {
                String txt = p.getText().replaceAll("[^0-9]", "");
                if (!txt.isEmpty()) nums.add(Double.parseDouble(txt));
            }
            nums.sort(Double::compareTo);
            System.out.println("✅ Cheapest flight: ₹" + nums.get(0));
            System.out.println("✅ Second cheapest flight: ₹" + nums.get(1));
        }

        // ==== OPEN GOOGLE IN NEW TAB ====
        js.executeScript("window.open('https://www.google.com','_blank');");
        var tabs = driver.getWindowHandles().toArray();
        driver.switchTo().window((String) tabs[tabs.length - 1]);
        Thread.sleep(3000);
    }

    @AfterClass
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }
}
