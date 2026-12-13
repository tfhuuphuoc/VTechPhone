package vtechphone.selenium;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import java.time.Duration;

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
        // Đã bỏ --incognito vì đôi khi nó làm Chrome bản mới bị crash lúc khởi động
        
        try {
            driver = new ChromeDriver(options);
            System.out.println("✅ Đã mở Chrome thành công!");
        } catch (Exception e) {
            System.out.println("❌ LỖI KHỞI TẠO CHROME: " + e.getMessage());
            e.printStackTrace();
            throw e; // 🔥 BẮT BUỘC PHẢI CÓ DÒNG NÀY ĐỂ BÁO LỖI THẬT
        }
        
        driver.manage().window().maximize();
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(20));
    }

    @AfterEach
    public void tearDown() {
        if (driver != null) {
            try { Thread.sleep(1000); } catch (Exception e) {} // Dừng 1s trước khi tắt để Chrome không bị treo ngầm
            driver.quit();
        }
    }
}