package vtechphone.selenium;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import java.time.Duration;
import java.util.List;

import vtechphone.selenium.pages.LoginPage;
import vtechphone.selenium.pages.ProductPage;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class E2ETest extends BaseTest {

    @Test
    @Order(1)
    public void testLogin_Fail_WrongPassword_LOG02() {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.navigateTo(baseUrl);
        loginPage.enterEmail("customer@gmail.com");
        loginPage.enterPassword("sai_mat_khau");
        loginPage.clickLogin();

        String error = loginPage.getErrorMessage();
        Assertions.assertTrue(error.contains("Email hoặc mật khẩu không đúng!"));
        System.out.println("✅ TEST LOGIN FAIL: PASS");
    }
    
    @Test
    @Order(2)
    public void testLogin_Success_LOG01() {
        System.out.println("⏳ BẮT ĐẦU CHẠY TEST ĐĂNG NHẬP THÀNH CÔNG (LOG-01)...");
        
        LoginPage loginPage = new LoginPage(driver);
        loginPage.navigateTo(baseUrl);
        
        // 1. Nhập thông tin tài khoản hợp lệ (Customer đã active)
        loginPage.enterEmail("customer@gmail.com");
        loginPage.enterPassword("123456");
        loginPage.clickLogin();

        // 2. Đợi hệ thống xử lý và chuyển hướng
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        
        // Chờ URL chuyển sang trang sản phẩm (/shop/products)
        wait.until(ExpectedConditions.urlContains("/shop/products"));
        
        // 3. Kiểm tra xem đã đăng nhập thành công chưa
        // Cách 1: Kiểm tra URL
        String currentUrl = driver.getCurrentUrl();
        Assertions.assertTrue(currentUrl.contains("/shop/products"), 
            "LỖI LOG-01: Không chuyển hướng về trang chủ sau khi đăng nhập!");
            
        // Cách 2: Kiểm tra xem nút "Đăng xuất" đã xuất hiện chưa (Bằng chứng của việc có Session)
        By btnLogout = By.cssSelector("a.btn-logout");
        boolean isLogoutBtnDisplayed = driver.findElement(btnLogout).isDisplayed();
        Assertions.assertTrue(isLogoutBtnDisplayed, 
            "LỖI LOG-01: Không tìm thấy nút Đăng xuất, có thể đăng nhập thất bại!");
            
        System.out.println("✅ TEST LOGIN SUCCESS (LOG-01): PASS");
    }

    @Test
    @Order(3)
    public void testLogout_Success_LOG15() {
        System.out.println("⏳ BẮT ĐẦU CHẠY TEST ĐĂNG XUẤT (LOG-15)...");
        
        LoginPage loginPage = new LoginPage(driver);
        loginPage.navigateTo(baseUrl);
        loginPage.enterEmail("customer@gmail.com");
        loginPage.enterPassword("123456");
        loginPage.clickLogin();

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        By btnLogout = By.cssSelector("a.btn-logout");
        
        // Đợi đăng nhập thành công
        wait.until(ExpectedConditions.elementToBeClickable(btnLogout));
        
        // 🔥 TỐI ƯU 1: Kiểm tra popup cảnh báo mật khẩu (Nếu không có sẽ bỏ qua ngay lập tức, không chờ 2s)
        List<WebElement> popups = driver.findElements(By.xpath("//button[contains(text(), 'OK')]"));
        if (!popups.isEmpty() && popups.get(0).isDisplayed()) {
            popups.get(0).click();
            System.out.println("👉 Đã tắt popup cảnh báo mật khẩu của Chrome.");
        }

        // Bấm Đăng xuất
        driver.findElement(btnLogout).click();

        // Xử lý hộp thoại confirm
        wait.until(ExpectedConditions.alertIsPresent());
        // 🔥 TỐI ƯU 2: Đã xóa bỏ dòng Thread.sleep(1000) dư thừa
        driver.switchTo().alert().accept();

        // Kiểm tra xem đã quay về trang sản phẩm chưa
        wait.until(ExpectedConditions.urlContains("/shop/products"));
        Assertions.assertTrue(driver.getCurrentUrl().contains("/shop/products"));
        System.out.println("✅ TEST LOGOUT: PASS");
    }
    
    @Test
    @Order(4)
    public void testProduct_CRUD_FullFlow() {
        System.out.println("⏳ BẮT ĐẦU CHẠY TEST CRUD...");
        
        // 1. Đăng nhập Admin
        LoginPage loginPage = new LoginPage(driver);
        loginPage.navigateTo(baseUrl);
        loginPage.enterEmail("admin@gmail.com");
        loginPage.enterPassword("123456");
        loginPage.clickLogin();

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("a.btn-logout")));
        System.out.println("👉 Đã đăng nhập Admin thành công. Chuẩn bị vào trang quản lý...");
        try { Thread.sleep(1500); } catch (Exception e) {}

        // 2. Vào trang Quản lý sản phẩm
        ProductPage productPage = new ProductPage(driver);
        productPage.navigateToAdminProducts(baseUrl);

        String originalName = "Test CRUD " + System.currentTimeMillis();
        String updatedName = originalName + " (Updated)";

        // [C]REATE
        System.out.println("👉 BƯỚC 1 (CREATE): Đang thêm sản phẩm " + originalName);
        productPage.clickAddProduct();
        productPage.enterProductName(originalName);
        productPage.enterProductPrice("15000000");
        productPage.enterProductStock("10");
        productPage.clickSave();

        Assertions.assertTrue(productPage.isProductExists(originalName), 
            "LỖI CREATE: Không tìm thấy sản phẩm vừa thêm trên giao diện!");
        System.out.println("✅ BƯỚC 1 THÀNH CÔNG: Đã thêm sản phẩm.");

        // [U]PDATE
        System.out.println("👉 BƯỚC 2 (UPDATE): Đang sửa tên thành " + updatedName);
        productPage.clickEditProduct(originalName);
        productPage.clearAndEnterProductName(updatedName); 
        productPage.clearAndEnterProductPrice("20000000"); 
        productPage.clickSave();

        Assertions.assertTrue(productPage.isProductExists(updatedName), 
            "LỖI UPDATE: Không tìm thấy sản phẩm với tên mới!");
        Assertions.assertFalse(productPage.isProductExists(originalName), 
            "LỖI UPDATE: Tên cũ vẫn còn tồn tại trên bảng!");
        System.out.println("✅ BƯỚC 2 THÀNH CÔNG: Đã sửa sản phẩm.");

        // [D]ELETE
        System.out.println("👉 BƯỚC 3 (DELETE): Đang xóa sản phẩm " + updatedName);
        productPage.clickDeleteProduct(updatedName); 

        Assertions.assertFalse(productPage.isProductExists(updatedName), 
            "LỖI DELETE: Sản phẩm vẫn chưa bị xóa khỏi giao diện!");
        System.out.println("✅ BƯỚC 3 THÀNH CÔNG: Đã xóa sản phẩm.");
        
        System.out.println("🎉 HOÀN THÀNH TOÀN BỘ TEST CRUD!");
    }
}