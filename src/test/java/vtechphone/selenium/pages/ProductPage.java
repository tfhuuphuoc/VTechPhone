package vtechphone.selenium.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import java.time.Duration;

public class ProductPage {
    private WebDriver driver;
    private WebDriverWait wait;

    private By btnAddProduct = By.xpath("//button[contains(@class, 'btn-primary') and contains(., 'Thêm sản phẩm')]");
    private By inputName = By.id("pName");
    private By inputPrice = By.id("pPrice");
    private By inputStock = By.id("pStock");
    private By btnSave = By.xpath("//form[@id='productForm']//button[@type='submit']");
    private By modalProduct = By.id("productModal"); // ID của Modal

    public ProductPage(WebDriver driver) { 
        this.driver = driver; 
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(15)); 
    }

    public void navigateToAdminProducts(String baseUrl) { 
        driver.get(baseUrl + "/admin/products"); 
        wait.until(ExpectedConditions.visibilityOfElementLocated(btnAddProduct));
        try { Thread.sleep(1500); } catch (Exception e) {}
    }

    public void clickAddProduct() { 
        wait.until(ExpectedConditions.elementToBeClickable(btnAddProduct)).click(); 
        wait.until(ExpectedConditions.visibilityOfElementLocated(inputName));
        try { Thread.sleep(1500); } catch (Exception e) {}
    }

    public void enterProductName(String name) { 
        driver.findElement(inputName).sendKeys(name); 
        try { Thread.sleep(500); } catch (Exception e) {}
    }

    public void enterProductPrice(String price) { 
        driver.findElement(inputPrice).sendKeys(price); 
        try { Thread.sleep(500); } catch (Exception e) {}
    }

    public void enterProductStock(String stock) { 
        driver.findElement(inputStock).sendKeys(stock); 
        try { Thread.sleep(500); } catch (Exception e) {}
    }

    public void clickSave() { 
        driver.findElement(btnSave).click(); 
        try { Thread.sleep(2000); } catch (Exception e) {}
        
        // 🔥 QUAN TRỌNG: Chờ cho cái Modal (hộp thoại) biến mất hoàn toàn khỏi màn hình
        wait.until(ExpectedConditions.invisibilityOfElementLocated(modalProduct));
        try { Thread.sleep(1000); } catch (Exception e) {}
    }

    // ==========================================
    // CÁC HÀM XỬ LÝ CLICK BẰNG JAVASCRIPT (TRÁNH LỖI BỊ CHE)
    // ==========================================

    public boolean isProductExists(String productName) {
        try {
            By productRow = By.xpath("//td[normalize-space(text())='" + productName + "']");
            
            new WebDriverWait(driver, Duration.ofSeconds(5))
                .until(ExpectedConditions.presenceOfElementLocated(productRow));
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public void clickEditProduct(String productName) {
        By editBtnLocator = By.xpath("//tr[td[contains(normalize-space(), '" + productName + "')]]//button[contains(@class, 'btn-outline-primary')]");
        WebElement editBtn = wait.until(ExpectedConditions.presenceOfElementLocated(editBtnLocator));
        
        // Dùng Javascript để cuộn xuống và ép click (tránh bị lỗi bị che)
        JavascriptExecutor js = (JavascriptExecutor) driver;
        js.executeScript("arguments[0].scrollIntoView(true);", editBtn);
        try { Thread.sleep(500); } catch (Exception e) {}
        js.executeScript("arguments[0].click();", editBtn);

        wait.until(ExpectedConditions.visibilityOfElementLocated(inputName));
        try { Thread.sleep(1000); } catch (Exception e) {}
    }

    public void clearAndEnterProductName(String newName) {
        driver.findElement(inputName).clear();
        try { Thread.sleep(500); } catch (Exception e) {}
        driver.findElement(inputName).sendKeys(newName);
        try { Thread.sleep(500); } catch (Exception e) {}
    }

    public void clearAndEnterProductPrice(String newPrice) {
        driver.findElement(inputPrice).clear();
        try { Thread.sleep(500); } catch (Exception e) {}
        driver.findElement(inputPrice).sendKeys(newPrice);
        try { Thread.sleep(500); } catch (Exception e) {}
    }

    public void clickDeleteProduct(String productName) {
        By deleteBtnLocator = By.xpath("//tr[td[contains(normalize-space(), '" + productName + "')]]//a[contains(@class, 'btn-outline-danger')]");
        WebElement deleteBtn = wait.until(ExpectedConditions.presenceOfElementLocated(deleteBtnLocator));
        
        // Dùng Javascript để cuộn xuống và ép click
        JavascriptExecutor js = (JavascriptExecutor) driver;
        js.executeScript("arguments[0].scrollIntoView(true);", deleteBtn);
        try { Thread.sleep(500); } catch (Exception e) {}
        js.executeScript("arguments[0].click();", deleteBtn);
        
        // Đợi hộp thoại xác nhận hiện lên, dừng 1.5s rồi bấm OK
        wait.until(ExpectedConditions.alertIsPresent());
        try { Thread.sleep(1000); } catch (Exception e) {}
        driver.switchTo().alert().accept();
        
        try { Thread.sleep(1000); } catch (Exception e) {}
    }
}