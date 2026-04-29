package test;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;

public class ExtentManager {
    private static ExtentReports extent;

    public static ExtentReports getInstance() {
        if (extent == null) {
            ExtentSparkReporter reporter = new ExtentSparkReporter("ParabankReport.html");
            reporter.config().setDocumentTitle("Parabank Test Report");
            reporter.config().setReportName("Automation Results");

            extent = new ExtentReports();
            extent.attachReporter(reporter);
            extent.setSystemInfo("Project", "Parabank");
            extent.setSystemInfo("Tester", "Ton Nom");
            extent.setSystemInfo("OS", System.getProperty("os.name"));
        }
        return extent;
    }
}