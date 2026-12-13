package vtechphone.selenium.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import java.time.Duration;

public class LoginPage {
    private WebDriver driver;
    private WebDriverWait wait;

    private By emailInput = By.name("email");
    private By passwordInput = By.name("password");
    private By loginBtn = By.cssSelector("button[type='submit']");
    private By errorMsg = By.className("alert-danger");

    public LoginPage(WebDriver driver) { 
        this.driver = driver; 
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    public void navigateTo(String baseUrl) { 
        driver.get(baseUrl + "/login"); 
        wait.until(ExpectedConditions.visibilityOfElementLocated(emailInput));
        try { Thread.sleep(1000); } catch (Exception e) {} // Dừng 1.5s
    }

    public void enterEmail(String email) { 
        driver.findElement(emailInput).sendKeys(email); 
        try { Thread.sleep(1000); } catch (Exception e) {} // Dừng 1s
    }
    
    public void enterPassword(String password) { 
        driver.findElement(passwordInput).sendKeys(password); 
        try { Thread.sleep(1000); } catch (Exception e) {}
    }
    
    public void clickLogin() { 
        driver.findElement(loginBtn).click(); 
        try { Thread.sleep(1000); } catch (Exception e) {} // Dừng 2s
    }
    
    public String getErrorMessage() { 
        return wait.until(ExpectedConditions.visibilityOfElementLocated(errorMsg)).getText(); 
    }
}