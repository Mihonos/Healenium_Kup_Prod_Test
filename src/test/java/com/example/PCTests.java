package com.example;

import com.epam.healenium.SelfHealingDriver;
import com.example.pages.HomePage;
import com.example.pages.SearchResultsPage;
import io.github.bonigarcia.wdm.WebDriverManager;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

import java.util.List;

public class PCTests {
    private SelfHealingDriver driver;

    @BeforeEach
     void setUp() {    
            WebDriverManager.chromedriver().setup(); // Auto latest ChromeDriver!    0
            ChromeOptions options = new ChromeOptions();    
           // options.addArguments("--headless"); // Commented: Visible browser    
         // CORRECT instantiation – use .create() factory method
            driver = SelfHealingDriver.create(new ChromeDriver(options));         
            driver.manage().window().maximize();}

    @Test
    void testScrapeModernPCsUnder499Eur() {
        driver.get("https://www.kupujemprodajem.com/");

        HomePage homePage = new HomePage(driver);
        homePage.searchForPCs("racunar gaming"); // Serbian for "PC gaming"

        SearchResultsPage resultsPage = new SearchResultsPage(driver);
        List<SearchResultsPage.PCConfig> configs = resultsPage.scrapePCConfigsUnder499Eur();

        // Divide & find most modern (simplest: top by recency heuristic in title, group)
        System.out.println("=== INTEL PCs ≤499€ ===");
        configs.stream()
            .filter(c -> c.cpuType() == SearchResultsPage.CpuType.INTEL)
            .sorted((a, b) -> Double.compare(b.priceEur(), a.priceEur())) // "Modern" = better value (higher price cap?)
            .limit(3)
            .forEach(c -> System.out.println(c.title() + " - " + String.format("%.2f€", c.priceEur())));

        System.out.println("\n=== AMD PCs ≤499€ ===");
        configs.stream()
            .filter(c -> c.cpuType() == SearchResultsPage.CpuType.AMD)
            .sorted((a, b) -> Double.compare(b.priceEur(), a.priceEur()))
            .limit(3)
            .forEach(c -> System.out.println(c.title() + " - " + String.format("%.2f€", c.priceEur())));

        // Assertions (expand for full test)
        assert !configs.isEmpty() : "No PC configs found!";
    }

    @AfterEach
    void tearDown() {
        if (driver != null) driver.quit();
    }
}

