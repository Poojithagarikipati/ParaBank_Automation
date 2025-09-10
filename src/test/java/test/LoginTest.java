package test;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;

import base.BaseTest;
import utils.ExcelData;

public class LoginTest extends BaseTest
{
	ExtentReports extent;
	ExtentTest test;
	WebDriver driver;
	
	@BeforeMethod
	public void setUp()
	{
		driver = new ChromeDriver();
		driver.manage().window().maximize();
		driver.get("https://parabank.parasoft.com/parabank/index.htm");
	}

	@Test(dataProvider = "loanData")
	public void testValidLogin(String username, String password) throws InterruptedException
	{
		test = BaseTest.extent.createTest("Login Test for user: " + username);

		WebElement Username = driver.findElement(By.xpath("//*[@id=\"loginPanel\"]/form/div[1]/input"));
		WebElement Password = driver.findElement(By.xpath("//*[@id=\"loginPanel\"]/form/div[2]/input"));
		WebElement LoginButton = driver.findElement(By.xpath("//input[@value='Log In']"));

		Username.clear();
		Username.sendKeys(username);
		Password.clear();
		Password.sendKeys(password);
		LoginButton.click();
		Thread.sleep(2000);
		
		String currentUrl = driver.getCurrentUrl();

		if (currentUrl.contains("overview.htm")){
			System.out.println("Login successful for user: " + username);
			Assert.assertTrue(true);
			test.pass("LogedIn successfully");
		}
		else{
			WebElement errorMsg = driver.findElement(By.xpath("//*[@id=\"rightPanel\"]/p"));
			String errorText = errorMsg.getText();
			System.out.println(" Login failed for user: " + username + ". Error: " + errorText);
			Assert.assertTrue(errorText.contains("The username and password could not be verified.") ||
				    errorText.contains("An internal error has occurred and has been logged."));
			test.pass("Incorrect Credentials");
		}
	}
	
	@DataProvider(name = "loanData")
	public Object[][] loanData() 
	{
		String filePath = "Book1.xlsx";
		return ExcelData.readExcelData(filePath, "Sheet1");
	}
	
	@AfterMethod
	public void tearDown() {
		if (driver != null) {
			driver.quit();
		}
	}
}
