package test;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;

import base.BaseTest;
import utils.ExcelData;

public class HomeLoanTest extends BaseTest 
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

	@DataProvider(name = "loanData")
	public Object[][] loanData(){
		String filePath = "Book1.xlsx";
		return ExcelData.readExcelData(filePath, "Sheet2");
	}

	@Test(dataProvider = "loanData")
	public void homeloan(String amount, String downpay,String account){
		test = BaseTest.extent.createTest("Applying Loan for the account: " +account);
		account = account.replace(".0", "").trim();	
		String statusMessage = "";
		
		WebElement requestLoanLink = wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//a[text()='Request Loan']")));
		requestLoanLink.click();

		WebElement loan = driver.findElement(By.id("amount"));
		loan.sendKeys(amount);

		WebElement DownPayment = driver.findElement(By.id("downPayment"));
		DownPayment.sendKeys(downpay);
		
		WebElement accountDropdown = wait.until(ExpectedConditions.presenceOfElementLocated(By.id("fromAccountId")));
		Select select = new Select(accountDropdown);
		select.selectByValue(account);

		WebElement Apply = driver.findElement(By.xpath("//input[@value='Apply Now']"));
		Apply.click();
		WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

		try{
			WebElement denied = wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".error")));
			statusMessage = denied.getText();
			System.out.println(account+"-Loan Denied-" + statusMessage);
			test.pass("Loan Denied");
		}catch (Exception e1){
			WebElement approved = wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//*[@id='loanRequestApproved']/p[1]")));
			statusMessage = approved.getText();
			System.out.println(account+"-Loan Approved-" + statusMessage);
			test.pass("Loan Approved");
		}
	}

	@AfterMethod
	public void tearDown(){
		if (driver != null){
			driver.quit();
		}
	}
}
