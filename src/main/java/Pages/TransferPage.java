package Pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.openqa.selenium.support.ui.Select;
import java.lang.String;

import java.time.Duration;
import java.util.List;


public class TransferPage {

    private WebDriver driver;
    private WebDriverWait wait;

    private final By linkTransfer = By.linkText("Transfer Funds");
    private By fromAccountSelect = By.id("fromAccountId");
    private By toAccountSelect = By.id("toAccountId");
    private By amountField = By.id("amount");
    private By transferButton = By.cssSelector("input[value='Transfer']");
    private By successTitle = By.xpath("//h1[contains(text(),'Transfer Complete')]");
    private By accountsOverviewLink = By.linkText("Accounts Overview");
    private By accountTable = By.id("accountTable");

    public TransferPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(60));
    }


    private double getAccountBalance(String accountNumber) {

        driver.findElement(accountsOverviewLink).click();

        wait.until(ExpectedConditions.visibilityOfElementLocated(accountTable));

        By balanceLocator = By.xpath(
                "//table[@id='accountTable']//tr[td/a[normalize-space()='"
                        + accountNumber.trim() + "']]/td[2]"
        );

        // Wait until specific account row is present
        WebElement balanceElement = wait.until(
                ExpectedConditions.visibilityOfElementLocated(balanceLocator)
        );

        String balanceText = balanceElement.getText()
                .replace("$", "")
                .replace(",", "")
                .trim();

        return Double.parseDouble(balanceText);
    }

    public void transferAccount(String amount) {

        // 1️⃣ Go to Accounts Overview
        driver.findElement(accountsOverviewLink).click();

        By accountsLocator = By.xpath("//table[@id='accountTable']//td/a");

        wait.until(ExpectedConditions.numberOfElementsToBeMoreThan(accountsLocator, 1));

        List<WebElement> accounts = driver.findElements(accountsLocator);

        System.out.println("Accounts found: " + accounts.size());

        if (accounts.size() < 2) {
            throw new RuntimeException("Not enough accounts to perform transfer. Found: " + accounts.size());
        }

        String fromAccNumber = accounts.get(0).getText().trim();
        String toAccNumber = accounts.get(1).getText().trim();

        if (fromAccNumber.equals(toAccNumber)) {
            throw new RuntimeException("From and To accounts are the same!");
        }

        double fromBalanceBefore = getAccountBalance(fromAccNumber);
        double toBalanceBefore = getAccountBalance(toAccNumber);

        System.out.println("From Account: " + fromAccNumber);
        System.out.println("To Account: " + toAccNumber);
        System.out.println("From Before: " + fromBalanceBefore);
        System.out.println("To Before: " + toBalanceBefore);

        // 2️⃣ Go to Transfer Funds page
        driver.findElement(linkTransfer).click();

        // 3️⃣ FROM dropdown
        WebElement fromDropdownElement = wait.until(
                ExpectedConditions.visibilityOfElementLocated(fromAccountSelect));

        Select fromAccount = new Select(fromDropdownElement);
        wait.until(d -> fromAccount.getOptions().size() > 1);

        selectByText(fromAccount, fromAccNumber);

        // 4️⃣ TO dropdown
        WebElement toDropdownElement = wait.until(
                ExpectedConditions.visibilityOfElementLocated(toAccountSelect));

        Select toAccount = new Select(toDropdownElement);
        wait.until(d -> toAccount.getOptions().size() > 1);

        selectByText(toAccount, toAccNumber);

        // 5️⃣ Enter amount
        WebElement amountInput = wait.until(
                ExpectedConditions.visibilityOfElementLocated(amountField));

        amountInput.clear();
        amountInput.sendKeys(amount);

        System.out.println("Entered amount: " + amount);
        double myamount = Double.parseDouble(amount);

        if (fromBalanceBefore > myamount) {
            // 6️⃣ Click Transfer
            wait.until(ExpectedConditions.elementToBeClickable(transferButton)).click();

            // 7️⃣ Wait for success
            wait.until(ExpectedConditions.visibilityOfElementLocated(successTitle));

            System.out.println("Transfer completed.");

            // 8️⃣ Go back to accounts
            driver.findElement(accountsOverviewLink).click();

            wait.until(ExpectedConditions.numberOfElementsToBeMoreThan(accountsLocator, 1));

            double fromBalanceAfter = getAccountBalance(fromAccNumber);
            double toBalanceAfter = getAccountBalance(toAccNumber);

            System.out.println("From After: " + fromBalanceAfter);
            System.out.println("To After: " + toBalanceAfter);

            double amountValue = Double.parseDouble(amount);

            // 9️⃣ Strong validation
            if (Math.abs(fromBalanceAfter - (fromBalanceBefore - amountValue)) > 0.01 ||
                    Math.abs(toBalanceAfter - (toBalanceBefore + amountValue)) > 0.01) {

                throw new RuntimeException("Balance validation failed after transfer!");
            }

            System.out.println("Transfer verified successfully ✅");
        }
    }



        private void selectByText(Select select, String value) {
            for (WebElement option : select.getOptions()) {
                if (option.getText().trim().equals(value.trim())) {
                    option.click();
                    return;
                }
            }

            throw new RuntimeException("Option not found in dropdown: " + value);
        }




















}