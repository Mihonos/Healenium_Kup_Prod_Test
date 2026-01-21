package com.example.pages;

import com.epam.healenium.SelfHealingDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;

public class HomePage extends BasePage {

    private static final String SEARCH_BOX_CLASS = "keywords";
    private static final String SEARCH_BUTTON_CLASS = "btn-search";

    public HomePage(SelfHealingDriver driver) {
        super(driver);
    }

    public void searchForPCs(String query) {
        // Wait for & fill search box safely
        waitForVisible(SEARCH_BOX_CLASS);
        WebElement searchBox = findByClass(SEARCH_BOX_CLASS);
        searchBox.clear();
        searchBox.sendKeys(query);

        // Safe click search
        safeClick(SEARCH_BUTTON_CLASS);
    }
}
