package com.example.validation.pages;

import com.example.qa.page.QaPageObject;
import com.example.qa.sync.WebSync;
import com.example.validation.support.Fixtures;
import org.openqa.selenium.By;

public class NetworkRenderPage extends QaPageObject {
    private static final By SECTION = By.tagName("section");
    private static final By SAVE = By.id("save");
    private static final By RESULT = By.id("result");

    private final WebSync section = web.withNetworkWait().within(SECTION);

    public void openSavePage() {
        getDriver().get(Fixtures.url("network-render.html"));
    }

    public void save() {
        section.click(SAVE);
    }

    public String confirmation() {
        return section.getText(RESULT);
    }
}
