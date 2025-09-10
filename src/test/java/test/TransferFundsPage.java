package test;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.*;

public class TransferFundsPage {
	WebDriver driver;
	WebDriverWait wait;

	public TransferFundsPage(WebDriver driver, WebDriverWait wait) {
		this.driver = driver;
		this.wait = wait;
	}

	public void goToTransferFunds() {
		driver.findElement(By.linkText("Transfer Funds")).click();
	}

	public void transferAmount(String amount, String fromAccountId, String toAccountId) {

		WebElement amountField = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("amount")));
		WebElement fromAccountDropdown = wait.until(ExpectedConditions.presenceOfElementLocated(By.id("fromAccountId")));
		WebElement toAccountDropdown = wait.until(ExpectedConditions.presenceOfElementLocated(By.id("toAccountId")));
		WebElement transferButton = driver.findElement(By.xpath("//input[@value='Transfer']"));

		amountField.clear();
		amountField.sendKeys(amount);

		Select fromSelect = new Select(fromAccountDropdown);
		Select toSelect = new Select(toAccountDropdown);

		wait.until(driver -> fromSelect.getOptions().size() > 1);
		wait.until(driver -> toSelect.getOptions().size() > 1);

		try {
			fromSelect.selectByValue(fromAccountId);
		}

		catch (Exception e) {
			throw new RuntimeException("FROM account ID not found in dropdown: " + fromAccountId);
		}

		try {
			toSelect.selectByValue(toAccountId);
		} catch (Exception e) {
			throw new RuntimeException("TO account ID not found in dropdown: " + toAccountId);
		}

		transferButton.click();
	}
	public boolean isTransferComplete() {
		WebElement msg = wait.until(
				ExpectedConditions.visibilityOfElementLocated(By.xpath("//h1[contains(text(),'Transfer Complete!')]")));
		return msg.isDisplayed();
	}
}
