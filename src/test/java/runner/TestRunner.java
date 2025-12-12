package runner;

import io.cucumber.testng.AbstractTestNGCucumberTests;
import io.cucumber.testng.CucumberOptions;
import net.masterthought.cucumber.Configuration;
import net.masterthought.cucumber.ReportBuilder;
import org.testng.annotations.AfterSuite;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

@CucumberOptions(
        monochrome = true,
        features = "src/test/resources/features/",
        glue = "stepdefinitions",
        tags = "@test_kpi_tiger6",
        plugin = {
                "pretty",
                "summary",
                "junit:target/junitreport.xml",
                "json:target/jsonreport.json",
                "html:target/cucumber-reports",
                "json:target/cucumber-report.json",
                "com.aventstack.extentreports.cucumber.adapter.ExtentCucumberAdapter:"
        }
)
public class TestRunner extends AbstractTestNGCucumberTests {

    @AfterSuite
    public static void generateReport() {
        generateCucumberReport();
    }

    private static void generateCucumberReport() {
        File reportOutputDirectory = new File("target/cucumber-html-report");
        List<String> jsonFiles = new ArrayList<>();
        jsonFiles.add("target/cucumber-report.json");

        String buildNumber = "1";
        String projectName = "myROPA";

        Configuration configuration = new Configuration(reportOutputDirectory, projectName);
        configuration.setBuildNumber(buildNumber);

        ReportBuilder reportBuilder = new ReportBuilder(jsonFiles, configuration);
        reportBuilder.generateReports();
    }
}