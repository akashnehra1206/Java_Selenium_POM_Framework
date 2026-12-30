package economist;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

import io.github.bonigarcia.wdm.WebDriverManager;

public class EconomistRegressionTest {
    private WebDriver driver;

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
