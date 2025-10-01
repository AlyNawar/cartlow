package pages;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import java.time.Duration;


public class Registration {
    private WebDriver driver;
    private String baseUrl = "https://cartlow.com/uae/en";
    private String baseRegisterPageUrl = "https://cartlow.com/customer/register";
    private String email = "aly@gmail.com";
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

    @Test(priority = 1) // Set explicit priority or use dependsOnMethods
    public void testOpenRegisterationPage() {
        WebElement registerElementBtn = driver.findElement(By.xpath("/html/body/div/header/div[1]/div/div[1]/div[3]/div[3]/div/div/div[2]/a[2]"));
        String registerPageUrl = registerElementBtn.getAttribute("href");
        Assert.assertEquals(registerPageUrl, baseRegisterPageUrl, "The Register link URL does not match the expected destination URL.");
    }

    @Test(dependsOnMethods = {"testOpenRegisterationPage"})
    public void changeLang()
    {
        // 1. LOCATE AND CLICK THE MAIN COUNTRY SELECTOR BUTTON (The visible UAE button/flag)
        // This XPath is a good general guess for the button containing "UAE" text.
        By currentLangButtonLocator = By.xpath("//button[contains(., 'UAE')]");

        WebElement dropdownTrigger = wait.until(
                ExpectedConditions.elementToBeClickable(currentLangButtonLocator)
        );

        // Use Javascript click to bypass common issues with dynamic elements
        JavascriptExecutor js = (JavascriptExecutor) driver;
        js.executeScript("arguments[0].click();", dropdownTrigger);

        // ----------------------------------------------------------------------------------

        // 2. WAIT FOR THE TARGET 'INTL' SUBMIT BUTTON TO BECOME CLICKABLE (Inside the now-open modal)
        By intlButtonLocator = By.xpath("//form/button[@type='submit' and .//span[text()='INTL']]");

        WebElement intlButton = wait.until(
                ExpectedConditions.elementToBeClickable(intlButtonLocator)
        );

        // 3. Click the button to switch the language
        intlButton.click(); // Use click() instead of submit() unless you are certain it's a form submit button

        // 4. Verification Step (Optional but recommended)
        wait.until(ExpectedConditions.urlContains("intl/en"));
    }

    @Test(dependsOnMethods = {"changeLang"})
    public void testRegisterFields()
    {
        driver.get(baseRegisterPageUrl);
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(20));

        WebElement emailFieldInput = wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.xpath("/html/body/div/main/div/div/div[2]/div/div/div/form/div[1]/input") // <-- Use your new, stable locator here
                )
        );

        emailFieldInput.sendKeys(email);
        WebElement submitBtn = driver.findElement(By.xpath("/html/body/div/main/div/div/div[2]/div/div/div/form/div[2]/button"));
        submitBtn.submit();

        WebElement proceedTocheckout = wait.until(
                ExpectedConditions.visibilityOfElementLocated(By.xpath("/html/body/div/main/div/div/div[2]/div/div/div[1]/button"))
        );
        proceedTocheckout.click();

        WebDriverWait wait2 = new WebDriverWait(driver, Duration.ofSeconds(20));

        WebElement mobileFieldNumber = wait2.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.xpath("/html/body/div/main/div/div/div[2]/div/div/div/form/div[1]/div/div[2]/div[1]/input")
                )
        );

        WebElement fullnameField = wait2.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.xpath("/html/body/div/main/div/div/div[2]/div/div/div/form/div[2]/input")
                )
        );

        WebElement selectGender = wait2.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.xpath("/html/body/div/main/div/div/div[2]/div/div/div/form/div[3]/select")
                )
        );

        WebElement password = wait2.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.xpath("/html/body/div/main/div/div/div[2]/div/div/div/form/div[4]/div[2]/input")
                )
        );

        WebElement confirmPassword = wait2.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.xpath("/html/body/div/main/div/div/div[2]/div/div/div/form/div[5]/div[2]/input")
                )
        );

        WebElement verifyPhoneBtn = wait2.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.xpath("/html/body/div/main/div/div/div[2]/div/div/div/form/div[6]/button")
                )
        );

        String passwordValue = "1234567@aA";

        Select genderSelect = new Select(selectGender);
        genderSelect.selectByValue("Male");
        mobileFieldNumber.sendKeys("+201113668688");
        fullnameField.sendKeys("Aly Khaled");
        password.sendKeys(passwordValue);
        confirmPassword.sendKeys(passwordValue);
        verifyPhoneBtn.submit();

        WebElement successElement = wait.until(
                ExpectedConditions.visibilityOfElementLocated(By.xpath("/html/body/div/main/div/div/div[2]/div/div/div/form/div[1]/input"))
        );

        // If the wait succeeds, the test passed the navigation
        System.out.println("Registration successful! Landed on the success page.");
    }

    @AfterClass
    public void teardown() {
        if (driver != null) {
            driver.quit();
        }
    }
}
