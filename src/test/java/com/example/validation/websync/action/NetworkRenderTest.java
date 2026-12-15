package com.example.validation.websync.action;

import com.example.qa.sync.WebSync;
import net.serenitybdd.junit5.SerenityJUnit5Extension;
import com.example.validation.support.Fixtures;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.openqa.selenium.By;

import static net.serenitybdd.core.Serenity.getDriver;
import static org.junit.jupiter.api.Assertions.assertEquals;

@ExtendWith(SerenityJUnit5Extension.class)
class NetworkRenderTest {
    @Test
    void attendLeRenduSansRejouerLeClic() {
        getDriver().get(Fixtures.url("network-render.html"));
        WebSync section = new WebSync().withNetworkWait().within(By.tagName("section"));
        for (int i = 1; i <= 2; i++) {
            section.click(By.id("save"));
            assertEquals("ok " + i, section.getText(By.id("result")));
        }
    }
}
