package com.example.pages;

import com.epam.healenium.SelfHealingDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class SearchResultsPage extends BasePage {

    private static final String RESULTS_CONTAINER_CLASS = "list_item"; // Heals if "mpBox-advertlist"
    private static final String TITLE_CLASS = "title";
    private static final String PRICE_CLASS = "price";

    public SearchResultsPage(SelfHealingDriver driver) {
        super(driver);
    }

    /** Scrape with wait + scroll for full results */
    public List<PCConfig> scrapePCConfigsUnder499Eur() {
        waitForVisible(RESULTS_CONTAINER_CLASS); // Wait post-search

        // Scroll to load more (simulate user scroll)
        scrollToElement(RESULTS_CONTAINER_CLASS);
        List<WebElement> adContainers = driver.findElements(By.className(RESULTS_CONTAINER_CLASS));
        List<PCConfig> configs = new ArrayList<>();

        for (WebElement ad : adContainers) {
            try {
                String titleText = ad.findElement(By.className(TITLE_CLASS)).getText().toLowerCase();
                String priceText = ad.findElement(By.className(PRICE_CLASS)).getText()
                    .replaceAll("[^0-9]", "").trim();

                double priceRsd = Double.parseDouble(priceText);
                double priceEur = priceRsd / 117.0; // 1 EUR ≈ 117 RSD

                if (priceEur <= 499) {
                    CpuType cpuType = classifyCpu(titleText);
                    if (cpuType != CpuType.UNKNOWN) {
                        configs.add(new PCConfig(titleText, priceEur, cpuType));
                    }
                }
            } catch (Exception e) {
                // Skip malformed ads
            }
        }
        return configs;
    }

    private CpuType classifyCpu(String title) {
        Pattern intelPattern = Pattern.compile("i[357]\\d?|core\\s*i[357]");
        Pattern amdPattern = Pattern.compile("ryzen\\s*5|ryzen\\s*7|amd\\s*ryzen");
        if (intelPattern.matcher(title).find()) return CpuType.INTEL;
        if (amdPattern.matcher(title).find()) return CpuType.AMD;
        return CpuType.UNKNOWN;
    }

    public record PCConfig(String title, double priceEur, CpuType cpuType) {}
    public enum CpuType { INTEL, AMD, UNKNOWN }
}

