package economist;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TestRule;
import org.junit.rules.TestWatcher;
import org.junit.runner.Description;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

import io.github.bonigarcia.wdm.WebDriverManager;

public class EconomistRegressionTest {
    private WebDriver driver;

    @Rule
    public TestRule captureFailureScreenshot = new TestWatcher() {
        @Override
        protected void failed(Throwable failure, Description description) {
            if (driver instanceof TakesScreenshot) {
                try {
                    Path evidenceDir = Paths.get("target", "failure-evidence");
                    Files.createDirectories(evidenceDir);
                    Path screenshot = evidenceDir.resolve(description.getMethodName() + ".png");
                    Files.copy(((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE).toPath(),
                            screenshot, StandardCopyOption.REPLACE_EXISTING);
                    System.out.println("Failure screenshot saved: " + screenshot);
                } catch (Exception screenshotFailure) {
                    System.err.println("Could not capture failure screenshot: " + screenshotFailure.getMessage());
                }
            }
        }
    };

    @Before
    public void setUp() {
        WebDriverManager.chromedriver().setup();
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--headless=new", "--no-sandbox", "--disable-dev-shm-usage", "--window-size=1440,1000");
        driver = new ChromeDriver(options);
    }

    @Test
    public void validateEconomistJobsJourney() throws Exception {
        driver.get("https://jobs.economist.com");

        HomePage home = new HomePage(driver);
        home.homeDisplayed();
        home.jobTitleDisplayed();
        home.locationDisplayed();
        home.radiusDisplayed();
        home.SectorDisplayed();
        home.FooterDisplayed();

        home.clickSignin();
        SignInPage signIn = new SignInPage(driver);
        signIn.verifySignInSection(driver);

        home.clickHomeTab();
        FindAJobPage findAJob = new FindAJobPage(driver);
        findAJob.clickAndVerifyFindJob(driver);

        home.clickHomeTab();
        JobAlert jobAlert = new JobAlert(driver);
        jobAlert.JobAlert.click();
        jobAlert.ClickJobAlertAndVerifyPage(driver);

        home.clickHomeTab();
        SearchRecruiters recruiters = new SearchRecruiters(driver);
        recruiters.SearchRecruitersLink.click();
        recruiters.clickSearchRecruitersAndVerifyPage(driver);

        home.clickHomeTab();
        JobsBLog blog = new JobsBLog(driver);
        blog.JobsBlogLink.click();
        blog.clickSearchRecruitersAndVerifyPage(driver);

        home.clickHomeTab();
        FooterLinks footer = new FooterLinks(driver);
        footer.verifyFooterLinks();

        home.clickHomeTab();
        home.verifyJobSearch("Manager");
        home.verifyViewDetailsPage();
    }

    @After
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }
}
