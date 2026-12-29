package com.example.taskflow;

import java.time.Duration;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class TaskFlowE2ETest {

    @Value("${local.server.port}")
    private int port;

    @Test
    void kullaniciGorevEklerIlerletirSiler() {
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--headless=new");
        WebDriver driver = new ChromeDriver(options);
        try {
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
            driver.get("http://localhost:" + port);

            driver.findElement(By.id("title")).sendKeys("Robot gorevi");
            driver.findElement(By.id("add")).click();

            String row = "//li[contains(., 'Robot gorevi')]";
            click(wait, row + "//button[@class='advance']");
            waitFor(wait, row + "//b[text()='DEVAM EDIYOR']");
            click(wait, row + "//button[@class='advance']");
            waitFor(wait, row + "//b[text()='TAMAMLANDI']");
            click(wait, row + "//button[@class='delete']");
            wait.until(ExpectedConditions.invisibilityOfElementLocated(By.xpath(row)));
        } finally {
            driver.quit();
        }
    }

    private void click(WebDriverWait wait, String xpath) {
        wait.until(ExpectedConditions.elementToBeClickable(By.xpath(xpath))).click();
    }

    private void waitFor(WebDriverWait wait, String xpath) {
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath(xpath)));
    }
}