package test;

import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class AccountsPage {
	private WebDriver driver;
	private WebDriverWait wait;

	public AccountsPage(WebDriver driver, WebDriverWait wait) {
		this.driver = driver;
		this.wait = wait;
	}

	public void goToAccountsOverview() {
		WebElement accountsOverviewLink = wait.until(ExpectedConditions.elementToBeClickable(By.linkText("Accounts Overview")));
		accountsOverviewLink.click();
	}

	public List<WebElement> getAccountLinks() {
		return wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(By.xpath("//table[@id='accountTable']//tr/td[1]/a")));
	}

	public void openAccountById(String accountId) {
		wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("accountTable")));
		wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//a[normalize-space(text())='" + accountId + "']"))).click();
	}

	public double getBalance() {
		WebElement balanceElement = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("balance")));

		String balanceText = "";
		int retries = 0;
		while ((balanceText == null || balanceText.trim().isEmpty()) && retries < 5) {
			balanceText = balanceElement.getText();
			if (balanceText.trim().isEmpty()) {
				try {
					Thread.sleep(500);
				} catch (InterruptedException e) {
					e.printStackTrace();
				}
			}
			retries++;
		}
		System.out.println("Balance text: " + balanceText);
		return parseBalance(balanceText);
	}

	private double parseBalance(String balanceText) {
		String clean = balanceText.replace("$", "").replace(",", "").trim();
		if (clean.isEmpty()) {
			throw new NumberFormatException("Balance text is empty");
		}
		return Double.parseDouble(clean);
	}
}
