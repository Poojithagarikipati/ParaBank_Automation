package test;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;

import base.BaseTest;
import utils.ExcelData;

public class EMITest extends BaseTest
{
	ExtentReports extent;
	ExtentTest test;
	WebDriver driver;
	WebDriverWait wait;

	@BeforeMethod
	public void setUp(){
		driver = new ChromeDriver();
		driver.manage().window().maximize();
		driver.get("https://parabank.parasoft.com/parabank/index.htm");

		wait = new WebDriverWait(driver, Duration.ofSeconds(10));

		WebElement username = wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//*[@id='loginPanel']/form/div[1]/input")));
		WebElement password = driver.findElement(By.xpath("//*[@id='loginPanel']/form/div[2]/input"));
		WebElement loginButton = driver.findElement(By.xpath("//input[@value='Log In']"));

		username.clear();
		username.sendKeys("john");
		password.clear();
		password.sendKeys("demo");
		loginButton.click();
	}

	@Test(dataProvider = "loanData")
	public void validateEMICalculation_For12MonthsLoan(String loanAmount, String downPayment, String account){
		account = account.replace(".0", "").trim();
		test = BaseTest.extent.createTest("EMI Generation for Loanamount: " + loanAmount);

		double principal = Double.parseDouble(loanAmount);
		double annualInterestRate = 10.0;
		int tenureMonths = 12;

		WebElement requestLoan = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//a[text()='Request Loan']")));
		requestLoan.click();

		WebElement amountField = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("amount")));
		WebElement downPaymentField = driver.findElement(By.id("downPayment"));

		WebElement accountDropdown = wait.until(ExpectedConditions.presenceOfElementLocated(By.id("fromAccountId")));
		Select select = new Select(accountDropdown);
		select.selectByValue(account);

		WebElement applyNowButton = driver.findElement(By.xpath("//input[@value='Apply Now']"));

		amountField.clear();
		amountField.sendKeys(loanAmount);
		downPaymentField.clear();
		downPaymentField.sendKeys(downPayment);
		applyNowButton.click();

		WebElement statusElement = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("loanStatus")));
		String status = statusElement.getText().trim();
		System.out.println("Loan Status: " + status);

		if (status.equalsIgnoreCase("Approved")) {
			double monthlyRate = (annualInterestRate / 12) / 100;
			double emi = (principal * monthlyRate * Math.pow(1 + monthlyRate, tenureMonths))
					/ (Math.pow(1 + monthlyRate, tenureMonths) - 1);
			emi = Math.round(emi * 100.0) / 100.0;

			System.out.println(" Loan Approved. Calculated EMI: $" + emi);
			test.pass("EMI calculated is: " + emi);
		} else if (status.equalsIgnoreCase("Denied")) {
			System.out.println(" Loan Denied for Loan Amount: " + loanAmount + " and Down Payment: " + downPayment);
			test.pass("EMI not Generated");
		} else {
			Assert.fail("Unexpected loan status: " + status);
			test.pass("EMI not Generated");
		}
	}

	@DataProvider(name = "loanData")
	public Object[][] loanData() {
		String filePath = "Book1.xlsx";
		return ExcelData.readExcelData(filePath, "Sheet2");
	}

	@AfterMethod
	public void tearDown() {
		if (driver != null) {
			driver.quit();
		}
	}
}
