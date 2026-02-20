package pikabutests;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.Arrays;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;


public class PikabuLoginTest {

    WebDriver driver;
    WebDriverWait wait;

    @Before
    public void setUp() {
        ChromeOptions options = new ChromeOptions();

        options.setExperimentalOption("useAutomationExtension", false);
        options.addArguments("--disable-blink-features=AutomationControlled");

        options.setExperimentalOption("excludeSwitches", Arrays.asList("enable-automation"));

        driver = new ChromeDriver(options);
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        driver.get("https://pikabu.ru/");
        driver.manage().window().maximize();
    }

    @After
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }

    @Test
    public void testPikabuLoginWithInvalidCredentials() {

        wait.until(ExpectedConditions.titleContains("Горячее"));
        String expectedTitle = "Горячее – самые интересные и обсуждаемые посты | Пикабу";
        String actualTitle = driver.getTitle();
        assertEquals("Заголовок главной страницы не соответствует ожидаемому!",
                expectedTitle, actualTitle);

        try {
            WebElement closeButton = wait.until(
                    ExpectedConditions.presenceOfElementLocated(
                            By.cssSelector("button[data-testid='suggest:header:closer']")
                    )
            );
            JavascriptExecutor js = (JavascriptExecutor) driver;
            js.executeScript("arguments[0].click();", closeButton);
            System.out.println("Баннер закрыт");
            Thread.sleep(500);
        } catch (Exception e) {
            System.out.println("Баннер не найден или не закрылся: " + e.getMessage());
        }

        try {
            wait.until(ExpectedConditions.presenceOfElementLocated(By.cssSelector("iframe[src*='autofill.yandex']")));
            driver.switchTo().frame("iframe");
            System.out.println("Переключились в iframe");

            WebElement closeIframeButton = wait.until(
                    ExpectedConditions.elementToBeClickable(
                            By.cssSelector("button[data-testid='suggest:header:closer']")
                    )
            );
            closeIframeButton.click();
            System.out.println("Крестик внутри iframe нажат");

            driver.switchTo().defaultContent();
            Thread.sleep(500);
        } catch (Exception e) {
            System.out.println("Не удалось закрыть iframe: " + e.getMessage());
            driver.switchTo().defaultContent();
        }

        WebElement loginButton = wait.until(
                ExpectedConditions.elementToBeClickable(
                        By.cssSelector("button.header-right-menu__login-button")
                )
        );
        loginButton.click();
        System.out.println("Клик по кнопке 'Войти' выполнен");

        WebElement modalTitle = wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.xpath("//div[contains(@class, 'auth__header') and text()='Войти']")
                )
        );
        assertTrue("Заголовок окна не отображается", modalTitle.isDisplayed());

        WebElement passwordField = wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.cssSelector("input[name='password']")
                )
        );
        assertTrue("Поле 'Пароль' не отображается", passwordField.isDisplayed());

        WebElement loginField = wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.cssSelector("input[name='username']")
                )
        );
        assertTrue("Поле 'Логин' не отображается", loginField.isDisplayed());

        loginField.sendKeys("Qwerty");
        passwordField.sendKeys("Qwerty");

        WebElement submitButton = wait.until(
                ExpectedConditions.presenceOfElementLocated(
                        By.cssSelector("#signin-form button[type='submit']")
                )
        );

        try {
            submitButton.click();
        } catch (ElementClickInterceptedException e) {
            System.out.println("Обычный клик не сработал, пробуем через JS");
            JavascriptExecutor js = (JavascriptExecutor) driver;
            js.executeScript("arguments[0].click();", submitButton);
        }
        System.out.println("Клик по кнопке 'Войти' выполнен");

        WebElement errorMessage = wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.xpath("//*[contains(text(), 'Ошибка')]")
                )
        );
        assertTrue("Сообщение об ошибке не отображается", errorMessage.isDisplayed());
        assertEquals("Текст ошибки не совпадает",
                "Ошибка. Вы ввели неверные данные авторизации",
                errorMessage.getText());
    }
}
