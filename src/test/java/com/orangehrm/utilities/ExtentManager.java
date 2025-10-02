package com.orangehrm.utilities;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;
import org.apache.commons.io.FileUtils;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Base64;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

public class ExtentManager {

    private static ExtentReports extent;
    private static ThreadLocal<ExtentTest> testLog = new ThreadLocal<>();
    private static Map<Long, WebDriver> driverMap= new HashMap<>();

    public static ExtentReports getReporter(){
        if(extent==null){
            String reportPath = System.getProperty("user.dir") +"/src/test/resources/extentreport/ExtentReport.html";
            ExtentSparkReporter spark = new ExtentSparkReporter(reportPath);
            spark.config().setReportName("Automation Test Report");
            spark.config().setDocumentTitle("OrangeHRM Report");
            spark.config().setTheme(Theme.DARK);
            extent = new ExtentReports();
            extent.attachReporter(spark);
            extent.setSystemInfo("Operating System", System.getProperty("os.name"));
            extent.setSystemInfo("Java version", System.getProperty("java.version"));
            extent.setSystemInfo("User Name", System.getProperty("user.name"));
        }
        return extent;
    }

    public static ExtentTest startTestEntry(String testName, String className){
        ExtentTest newTest = getReporter().createTest(testName)
                .assignCategory(Thread.currentThread().getName())
                .assignCategory(className);
        testLog.set(newTest);
        return newTest;
    }

    public static void endTestLog(){
        getReporter().flush();
    }

    public static ExtentTest getTestLog(){
        return testLog.get();
    }

    public static String getTestName(){
        ExtentTest currentTestLog = getTestLog();
        if(currentTestLog != null){
            return currentTestLog.getModel().getName();
        } else{
            return "No test is currently active";
        }
    }

    public static void logStep(String logMessage){
        getTestLog().info(logMessage);
    }

    public static void logStepWithScreenshot(WebDriver driver, String logMessage, String screenShotMessage){
        getTestLog().pass(logMessage);
        attachScreenshot(driver, screenShotMessage);
    }

    public static void logStepValidationForAPI(String logMessage){
        getTestLog().pass(logMessage);
    }

    public static void logFailure(WebDriver driver, String logMessage, String screenShotMessage){
        String colorMessage = String.format("<span style='color:red;'>%s</span>", logMessage);
        getTestLog().fail(colorMessage);
        attachScreenshot(driver, screenShotMessage);
    }

    public static void logFailureAPI(String logMessage){
        String colorMessage = String.format("<span style='color:red;'>%s</span>", logMessage);
        getTestLog().fail(colorMessage);
    }

    public static void logSkip(String logMessage){
        String colorMessage = String.format("<span style='color:orange;'>%s</span>", logMessage);
        getTestLog().skip(colorMessage);
    }

    public static String takeScreenShot(WebDriver driver, String screenShotName) throws IOException {
        TakesScreenshot ts = (TakesScreenshot)driver;
        File src = ts.getScreenshotAs(OutputType.FILE);
        String timeStamp = new SimpleDateFormat("yyyy-MM-dd_HH-mm-ss").format(new Date());
        String desPath = System.getProperty("user.dir") +"/src/test/resources/screenshots/" + screenShotName + "_" + timeStamp + ".png";
        File finalPath = new File(desPath);
        FileUtils.copyFile(src, finalPath);
        String base64Format = convertToBase64(finalPath);
        return base64Format;
    }

    public static String convertToBase64(File screenShotFile){
        String base64Format="";
        try {
            byte[] fileContent = FileUtils.readFileToByteArray(screenShotFile);
            base64Format = Base64.getEncoder().encodeToString(fileContent);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        return base64Format;
    }

    public static void attachScreenshot(WebDriver driver, String message){
        try {
            String screenShotBase64 = takeScreenShot(driver, getTestName());
            getTestLog().info(message, com.aventstack.extentreports.MediaEntityBuilder.createScreenCaptureFromBase64String(screenShotBase64).build());
        } catch (IOException e) {
            getTestLog().fail("Failed");
            e.printStackTrace();
        }
    }

    public static void registerDriver(WebDriver driver){
        driverMap.put(Thread.currentThread().getId(), driver);
    }

}
