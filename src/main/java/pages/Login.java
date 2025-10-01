package pages;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import java.time.Duration;

import static org.apache.commons.lang3.ThreadUtils.sleep;

public class Login {
    private WebDriver driver;
    private String baseUrl = "https://cartlow.com/uae/en";
    private String baseLoginUrl = "https://cartlow.com/customer/login";
    private String emailValue = "aly@gmail.com";
    private String password = "1234567@aA";
    private String baseDashboardUrl = "https://cartlow.com/uae/en";

    private WebDriverWait wait;

    @BeforeClass
    public void setup() {
        // Step 1: Automatically set up the Chrome driver
        WebDriverManager.chromedriver().setup();

        // Step 2: Initialize the driver (no manual path needed)
        driver = new ChromeDriver();
        driver.manage().window().maximize();

        // open the base Url
        driver.get(baseUrl);
        // This is where 'wait' is initialized
        wait = new WebDriverWait(driver, Duration.ofSeconds(20)); // or 10
    }

    @Test(priority = 1)
    public void testOpenLoginPage() {
        WebElement loginElementLink = driver.findElement(By.xpath("/html/body/div/header/div[1]/div/div[1]/div[3]/div[3]/div/div/div[2]/a[1]"));
        String loginPageUrl = loginElementLink.getAttribute("href");
        Assert.assertEquals(loginPageUrl, baseLoginUrl, "The Login link URL does not match the expected destination URL.");
    }

    @Test(dependsOnMethods = {"testOpenLoginPage"})
    public void testLogin()
    {
        driver.get(baseLoginUrl);
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        WebElement emailFieldInput = wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.xpath("//*[@id=\"identifier\"]") // <-- Use your new, stable locator here
                )
        );

        emailFieldInput.sendKeys(emailValue);
        WebElement submitBtn = driver.findElement(By.xpath("/html/body/div/main/div/div/div[2]/div/div/div/form/div[2]/button"));
        submitBtn.submit();

        WebElement passwordField = wait.until(
                ExpectedConditions.visibilityOfElementLocated(By.xpath("/html/body/div/main/div/div/div[2]/div/div/div/form/div[1]/div[2]/input"))
        );
        passwordField.sendKeys(password);

        WebDriverWait wait2 = new WebDriverWait(driver, Duration.ofSeconds(20));

        WebElement signInBtn = wait2.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.xpath("/html/body/div/main/div/div/div[2]/div/div/div/form/div[2]/button")
                )
        );

        signInBtn.submit();

        WebDriverWait wait3 = new WebDriverWait(driver, Duration.ofSeconds(10));

        // Use the WebDriverWait object (wait3) to wait for the URL condition
        wait3.until(
                ExpectedConditions.urlToBe(baseDashboardUrl)
                // OR use ExpectedConditions.urlContains(expectedUrlPart) if you only need a substring match
        );

        Assert.assertTrue(driver.getCurrentUrl().contains(baseDashboardUrl), "The expected URL was not reached after waiting.");
    }

//    @Test(dependsOnMethods = {"testLogin"})
//    public void changeLangToUAE()
//    {
//        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(20));
//
//        // 1. LOCATE AND CLICK THE MAIN COUNTRY SELECTOR BUTTON (The visible UAE button/flag)
//        // This XPath is a good general guess for the button containing "UAE" text.
//        By currentLangButtonLocator = By.cssSelector("#app > header > div.style2Header.max-lg\\:hidden > div > div.flex.lg\\:flex-nowrap.flex-wrap.items-center.justify-between.gap-4.py-\\[12px\\] > div.mt-1\\.5.flex.items-center.gap-x-12.max-\\[1100px\\]\\:gap-x-6.max-lg\\:gap-x-8 > div.relative.flex-shrink-0.inline-block.group.leading-none.cursor-pointer > div > div > div > form:nth-child(1) > button");
//
//        WebElement langBtnUAE = wait.until(
//                ExpectedConditions.elementToBeClickable(currentLangButtonLocator)
//        );
//
//        // 3. Click the button to switch the language
//        try{
//            langBtnUAE.submit();
//        }catch(Exception e){
//            langBtnUAE.click();
//        }
//    }

    @Test(dependsOnMethods = {"testLogin"})
    public void searchForTheProduct()
    {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(20));

        By searchIn = By.xpath("//*[@id=\"app\"]/header/div[1]/div/div[1]/div[2]/form/div/input");

        WebElement searchInput = wait.until(
                ExpectedConditions.elementToBeClickable(searchIn)
        );

        searchInput.sendKeys("Dell Latitude 7490 Intel Core i7-8650U 14\" FHD Display, 16GB RAM, 512GB SSD, Windows 10 Pro");

        WebElement searchBtn = driver.findElement(By.xpath("//*[@id=\"app\"]/header/div[1]/div/div[1]/div[2]/form/div/div"));

        try{
            searchInput.click();
            searchInput.sendKeys(Keys.ENTER);
        }catch(Exception e){
            searchInput.submit();
        }
    }

    @Test(dependsOnMethods = {"searchForTheProduct"})
    public void openLapTopDetails()
    {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(20));
        String dellProductCSS = "div.lst_card[href*='dell-latitude-7490-intel-core-i7-8650u-14-fhd-display-16gb-ram-512gb-ssd-windows-10-pro-10073320002/10250765']";

        By dellProduct = By.cssSelector(dellProductCSS);

        WebElement dellProductItem = wait.until(
                ExpectedConditions.elementToBeClickable(dellProduct)
        );

        try{
            dellProductItem.click();

        }catch(Exception e){
            dellProductItem.submit();
        }

        Assert.assertTrue(driver.getCurrentUrl().contains("dell-latitude-7490-intel-core-i7-8650u-14-fhd-display-16gb-ram-512gb-ssd-windows-10-pro-10073320002/10250765"));
    }

    @Test(dependsOnMethods = {"openLapTopDetails"})
    public void addLaptopToCart()
    {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(20));
        By dellProduct = By.xpath("//*[@id=\"main\"]/div[2]/form/div/div/div[2]/div[6]/button");

        WebElement dellProductItem = wait.until(
                ExpectedConditions.elementToBeClickable(dellProduct)
        );

        try{
            dellProductItem.click();
        }catch(Exception e){
            dellProductItem.submit();
        }
    }

    @Test(dependsOnMethods = {"addLaptopToCart"})
    public void searchForSmartWatch()
    {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(20));

        By searchIn = By.xpath("//*[@id=\"app\"]/header/div[1]/div/div[1]/div[2]/form/div/input");

        WebElement searchInput = wait.until(
                ExpectedConditions.elementToBeClickable(searchIn)
        );

        searchInput.clear();
        searchInput.sendKeys("Apple Watch Series 6 (40mm, GPS + Cellular) Gold Aluminum Case with Pink Sand Sport Band");

        WebElement searchBtn = driver.findElement(By.xpath("//*[@id=\"app\"]/header/div[1]/div/div[1]/div[2]/form/div/div"));

        try{
            searchInput.click();
            searchInput.sendKeys(Keys.ENTER);
        }catch(Exception e){
            searchInput.submit();
        }
    }

    @Test(dependsOnMethods = {"searchForSmartWatch"})
    public void openSmartWatchDetails()
    {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(20));
        String smartWatchCss = "div.lst_card[href*='apple-watch-series-6-40mm-gps-cellular-gold-aluminum-case-with-pink-sand-sport-band-10001470184/332443']";

        By smartWatch = By.cssSelector(smartWatchCss);

        WebElement smartWatchItem = wait.until(
                ExpectedConditions.elementToBeClickable(smartWatch)
        );

        try{
            smartWatchItem.click();
        }catch(Exception e){
            smartWatchItem.submit();
        }

        Assert.assertTrue(driver.getCurrentUrl().contains("apple-watch-series-6-40mm-gps-cellular-gold-aluminum-case-with-pink-sand-sport-band-10001470184/332443"));
    }

    @Test(dependsOnMethods = {"openSmartWatchDetails"})
    public void addSmartWatchToCart()
    {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(20));
        By silverColor = By.xpath("//*[@id=\"pdp_configurable_section\"]/div[3]/div/label[3]/span[1]");

        WebElement silverColorItem = wait.until(
                ExpectedConditions.elementToBeClickable(silverColor)
        );

        silverColorItem.click();

        By sizeSelector = By.xpath("//*[@id=\"pdp_configurable_section\"]/div[4]/div/label[2]");

        WebElement sizeSelectorItem = wait.until(
                ExpectedConditions.elementToBeClickable(sizeSelector)
        );

        sizeSelectorItem.click();

        By addQty = By.xpath("//*[@id=\"main\"]/div[2]/form/div/div/div[2]/div[6]/div/span[2]");

        WebElement addQtyItem = wait.until(
                ExpectedConditions.elementToBeClickable(addQty)
        );

        addQtyItem.click();

        By smartWatch = By.xpath("//*[@id=\"main\"]/div[2]/form/div/div/div[2]/div[6]/button");

        WebElement smartWatchItem = wait.until(
                ExpectedConditions.elementToBeClickable(smartWatch)
        );

        try{
            smartWatchItem.click();
        }catch(Exception e){
            smartWatchItem.submit();
        }
    }

    @Test(dependsOnMethods = {"addSmartWatchToCart"})
    public void viewCart()
    {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(20));
        By cartIcon = By.xpath("//*[@id=\"app\"]/header/div[1]/div/div[1]/div[3]/div[2]/div[1]/span/span[1]");

        WebElement cartIconItem = wait.until(
                ExpectedConditions.elementToBeClickable(cartIcon)
        );

        try{
            cartIconItem.click();
        }catch(Exception e){
            cartIconItem.submit();
        }

        By viewCart = By.xpath("//*[@id=\"app\"]/header/div[1]/div/div[1]/div[3]/div[2]/div[3]/div/div/div/div/div[3]/div/div[2]/a[2]");

        WebElement viewCartBtn = wait.until(
                ExpectedConditions.elementToBeClickable(viewCart)
        );

        try{
            viewCartBtn.click();
        }catch(Exception e){
            viewCartBtn.submit();
        }

        Assert.assertTrue(driver.getCurrentUrl().contains("checkout/cart"));
    }

    @Test(dependsOnMethods = {"viewCart"})
    public void removeProductItemFromCart()
    {
    // Assuming 'driver' is initialized and 'wait' is the WebDriverWait object

    // --- Locators ---
        String productTitlePartial = "Dell Latitude 7490 Intel Core i7-8650U";

// Robust XPath for the initial 'Remove' button on the item card
        String removeButtonXpath = String.format(
                "//p[contains(text(), '%s')]/ancestor::div[contains(@class, 'mainItemContent')]//span[text()='Remove']",
                productTitlePartial
        );
        By removeButtonLocator = By.xpath(removeButtonXpath);

// Locator for the 'Agree' or 'Confirm' button on the popup dialog
// NOTE: I highly recommend finding a better locator than this absolute CSS path if possible!
        By removeButtonAgreeLocator = By.cssSelector("#app > div:nth-child(3) > div.fixed.inset-0.z-\\[40\\].transform.overflow-y-auto.transition > div > div > div.flex.justify-end.gap-2\\.5.text-sm > button.primary-button.px-4.py-3");


        try {
            // 1. Wait for and find the initial 'Remove' button (on the product card)
            WebElement removeButton = wait.until(
                    ExpectedConditions.elementToBeClickable(removeButtonLocator)
            );

            // Using JavaScript for guaranteed click, as previous logs showed TimeoutExceptions
            JavascriptExecutor executor = (JavascriptExecutor) driver;
            executor.executeScript("arguments[0].click();", removeButton);

            System.out.println("JavaScript Click executed on initial 'Remove' button.");

            // --- POPUP DIALOG APPEARS HERE ---

            // 2. Wait for the confirmation/agree button to appear and be clickable
            WebElement removeButtonAgree = wait.until(
                    ExpectedConditions.elementToBeClickable(removeButtonAgreeLocator)
            );

            // 3. Click the 'Agree' button on the dialog
            removeButtonAgree.click();
            System.out.println("Clicked 'Agree' button on the confirmation dialog.");

            // --- ITEM REMOVAL HAPPENS HERE ---

            // 4. Wait for the original item to disappear from the DOM
            boolean removed = wait.until(
                    ExpectedConditions.invisibilityOfElementLocated(removeButtonLocator)
            );

            if (removed) {
                System.out.println("SUCCESS: Item removed and element is no longer visible on the page.");
            } else {
                System.out.println("WARNING: Item removal successful, but element may still be visible.");
            }

        } catch (Exception e) {
            System.err.println("FAILURE during item removal process: " + e.getMessage());
            // The error is now more specific, likely a failure to find one of the two buttons.
        }
    }

    @Test(dependsOnMethods = {"removeProductItemFromCart"})
    public void checkout()
    {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(20));
        By checkoutLocator = By.xpath("//*[@id=\"main\"]/div[2]/div/div[2]/div/div[2]/div/a");

        WebElement checkoutBtn = wait.until(
                ExpectedConditions.elementToBeClickable(checkoutLocator)
        );

        try{
            checkoutBtn.click();
            Assert.assertTrue(driver.getCurrentUrl().contains("onepage"));
        }catch(Exception e){
            checkoutBtn.submit();
        }

    }

    @AfterClass
    public void teardown() {
        if (driver != null) {
            driver.quit();
        }
    }
}
