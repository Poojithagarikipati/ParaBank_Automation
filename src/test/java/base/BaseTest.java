package base;

import org.testng.annotations.AfterSuite;
import org.testng.annotations.BeforeSuite;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;

public class BaseTest {
    public static ExtentReports extent;

    @BeforeSuite(alwaysRun = true)
    public void setupReport()
    {
        if (extent == null) {
            ExtentSparkReporter spark = new ExtentSparkReporter("Report.html");
            extent = new ExtentReports();
            extent.attachReporter(spark);
            extent.setSystemInfo("Tester", "Poojitha");
        }
    }

    @AfterSuite(alwaysRun = true)
    public void flushReport() {
        if (extent != null) {
            extent.flush();
        }
    }
}
