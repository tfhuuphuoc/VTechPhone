package vtechphone.selenium;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

public class BaseTest {
    protected WebDriver driver;
    protected String baseUrl = "http://localhost:8080/VTechPhone";

    @BeforeEach
    public void setUp() {
        System.out.println("⏳ Đang khởi tạo ChromeDriver...");
        WebDriverManager.chromedriver().setup();
        
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--remote-allow-origins=*");
        options.addArguments("--disable-gpu");
        options.addArguments("--no-sandbox");
        options.addArguments("--disable-dev-shm-usage");
        
        // 🔥 QUAN TRỌNG 1: Tắt tính năng lưu mật khẩu và cảnh báo rò rỉ mật khẩu
        Map<String, Object> prefs = new HashMap<>();
        prefs.put("credentials_enable_service", false);
        prefs.put("profile.password_manager_enabled", false);
        prefs.put("profile.password_manager_leak_detection", false); // Chặn popup cảnh báo
        options.setExperimentalOption("prefs", prefs);
        
        // 🔥 QUAN TRỌNG 2: Tạo thư mục profile tạm thời để tránh xung đột
        String userDataDir = System.getProperty("java.io.tmpdir") + "chrome_test_" + System.currentTimeMillis();
        options.addArguments("--user-data-dir=" + userDataDir);
        
        // Chạy Headless trên GitHub Actions
        if (System.getenv("CI") != null) {
            options.addArguments("--headless=new");
            System.out.println("🤖 Đang chạy trên GitHub Actions (Headless Mode)");
        }
        
        try {
            driver = new ChromeDriver(options);
            System.out.println("✅ Đã mở Chrome thành công!");
        } catch (Exception e) {
            System.out.println("❌ LỖI KHỞI TẠO CHROME: " + e.getMessage());
            throw e; 
        }
        
        driver.manage().window().maximize();
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(15));
    }

    @AfterEach
    public void tearDown() {
        if (driver != null) {
            try { Thread.sleep(1000); } catch (Exception e) {}
            driver.quit();
        }
    }
}