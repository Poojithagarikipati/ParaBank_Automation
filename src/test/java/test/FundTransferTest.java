package test;

import java.time.Duration;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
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
	
public class FundTransferTest extends BaseTest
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
    
    @DataProvider(name = "TransferData")
	public Object[][] loanData(){
		String filePath = "Book1.xlsx";
		return ExcelData.readExcelData(filePath, "Sheet3");
	}

    @Test(dataProvider = "TransferData")
    public void transferFundsAndValidateBalances(String amount,String from,String to) 
    {    	
		test = BaseTest.extent.createTest("Validating Fund Transfer of account: "+from);
    	
    	from = from.replace(".0", "").trim();
        to = to.replace(".0", "").trim();
        amount = amount.replace(".0", "").trim();
    	
        AccountsPage accountsPage = new AccountsPage(driver, wait);
        TransferFundsPage transferFundsPage = new TransferFundsPage(driver, wait);

        accountsPage.goToAccountsOverview();

        List<WebElement> accounts = accountsPage.getAccountLinks();
        Assert.assertTrue(accounts.size() >= 2, "Not enough accounts to perform transfer.");

        accountsPage.openAccountById(from);
        double fromBalanceBefore = accountsPage.getBalance();
        driver.navigate().back();

        accountsPage.openAccountById(to);
        double toBalanceBefore = accountsPage.getBalance();
        driver.navigate().back();
        
        transferFundsPage.goToTransferFunds();

        transferFundsPage.transferAmount(amount, from, to);
        Assert.assertTrue(transferFundsPage.isTransferComplete(), "Transfer Complete!");
        accountsPage.goToAccountsOverview();

        System.out.println("After Transfering the amount");
        test.pass("Transfered Sucessfully");
        
        accountsPage.openAccountById(from);
        double fromBalanceAfter = accountsPage.getBalance();
        driver.navigate().back();

        accountsPage.openAccountById(to);
        double toBalanceAfter = accountsPage.getBalance();
        driver.navigate().back();

        double transferAmtDouble = Double.parseDouble(amount);

        Assert.assertEquals(fromBalanceAfter, fromBalanceBefore - transferAmtDouble,0.01);
        Assert.assertEquals(toBalanceAfter, toBalanceBefore + transferAmtDouble,0.01);
    } 	

	@AfterMethod
	public void tearDown(){
		if (driver != null){
			driver.quit();
		}
	}		
}
