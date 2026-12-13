package vtechphone.servlet;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import vtechphone.entity.User;
import vtechphone.service.UserService;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

public class AuthServletTest {

    @Mock
    private UserService userService;

    @Mock
    private HttpServletRequest request;

    @Mock
    private HttpServletResponse response;

    @Mock
    private HttpSession session;

    @Mock
    private RequestDispatcher dispatcher;

    @InjectMocks
    private AuthServlet authServlet;

    @BeforeEach
    public void setUp() {
        // Khởi tạo các @Mock và @InjectMocks
        MockitoAnnotations.openMocks(this);
        
        // Giả lập các hành vi chung của request
        when(request.getSession()).thenReturn(session);
        when(request.getRequestDispatcher(anyString())).thenReturn(dispatcher);
    }

    // ==========================================
    // NHÓM 1: TEST CHỨC NĂNG ĐĂNG NHẬP (LOGIN)
    // ==========================================

    @Test
    public void testLogin_Success() throws Exception {
        // TC: LOG-01
        when(request.getServletPath()).thenReturn("/login");
        when(request.getMethod()).thenReturn("POST");
        when(request.getParameter("email")).thenReturn("customer@gmail.com");
        when(request.getParameter("password")).thenReturn("123456");

        User mockUser = new User();
        mockUser.setActive(true); // Tài khoản đã được kích hoạt
        mockUser.setRoleId(3);
        
        // Giả lập service trả về user hợp lệ
        when(userService.loginByEmail(anyString(), anyString())).thenReturn(mockUser);

        authServlet.service(request, response);

        // Kiểm tra xem session có lưu user không
        verify(session).setAttribute(eq("user"), any(User.class));
        // Kiểm tra xem có chuyển hướng về trang chủ không
        verify(response).sendRedirect(contains("/home"));
    }

    @Test
    public void testLogin_Fail_WrongPassword() throws Exception {
        // TC: LOG-02
        when(request.getServletPath()).thenReturn("/login");
        when(request.getMethod()).thenReturn("POST");
        when(request.getParameter("email")).thenReturn("customer@gmail.com");
        when(request.getParameter("password")).thenReturn("sai_mat_khau");

        // Giả lập service trả về null (sai mật khẩu)
        when(userService.loginByEmail(anyString(), anyString())).thenReturn(null);

        authServlet.service(request, response);

        // Kiểm tra xem có báo lỗi và ở lại trang login không
        verify(request).setAttribute(eq("error"), contains("Email hoặc mật khẩu không đúng!"));
        verify(dispatcher).forward(request, response);
    }

    @Test
    public void testLogin_Fail_InactiveAccount() throws Exception {
        when(request.getServletPath()).thenReturn("/login");
        when(request.getMethod()).thenReturn("POST");
        when(request.getParameter("email")).thenReturn("inactive@gmail.com");
        when(request.getParameter("password")).thenReturn("123456");

        User mockUser = new User();
        mockUser.setActive(false); // Tài khoản bị khóa
        when(userService.loginByEmail(anyString(), anyString())).thenReturn(mockUser);

        // Giả lập dispatcher trả về trang verify-email.jsp
        when(request.getRequestDispatcher("/auth/verify-email.jsp")).thenReturn(dispatcher);

        authServlet.service(request, response);

        // Kiểm tra xem có lưu pendingEmail vào session không
        verify(session).setAttribute(eq("pendingEmail"), eq("inactive@gmail.com"));
        // Kiểm tra xem có forward sang trang xác thực không
        verify(dispatcher).forward(request, response);
    }

    @Test
    public void testLogin_Fail_EmptyEmail() throws Exception {
        // TC: LOG-05 (Bỏ trống Email)
        when(request.getServletPath()).thenReturn("/login");
        when(request.getMethod()).thenReturn("POST");
        when(request.getParameter("email")).thenReturn(""); // Email rỗng
        when(request.getParameter("password")).thenReturn("123456");

        authServlet.service(request, response);

        verify(request).setAttribute(eq("error"), contains("Vui lòng nhập email!"));
        verify(dispatcher).forward(request, response);
    }

    // ==========================================
    // NHÓM 2: TEST CHỨC NĂNG ĐĂNG KÝ (REGISTER)
    // ==========================================

    @Test
    public void testRegister_Fail_InvalidEmail() throws Exception {
        // TC: REG-02 (Sai định dạng email)
        when(request.getServletPath()).thenReturn("/register");
        when(request.getMethod()).thenReturn("POST");
        
        // 🔥 BỔ SUNG: Mock fullName hợp lệ để code vượt qua vòng kiểm tra đầu tiên
        when(request.getParameter("fullname")).thenReturn("Nguyen Van A");
        
        // Mock email sai định dạng (Yahoo thay vì Gmail)
        when(request.getParameter("email")).thenReturn("test@yahoo.com"); 
        
        // Mock phone hợp lệ
        when(request.getParameter("phone")).thenReturn("0987654321");

        authServlet.service(request, response);

        verify(request).setAttribute(eq("error"), contains("Email phải là Gmail hợp lệ"));
        verify(dispatcher).forward(request, response);
    }

    @Test
    public void testRegister_Fail_ShortPassword() throws Exception {
        // TC: REG-03 (Mật khẩu dưới 6 ký tự)
        when(request.getServletPath()).thenReturn("/register");
        when(request.getMethod()).thenReturn("POST");
        when(request.getParameter("fullname")).thenReturn("Nguyen Van A");
        when(request.getParameter("email")).thenReturn("test@gmail.com");
        when(request.getParameter("password")).thenReturn("12345"); // Chỉ 5 ký tự
        when(request.getParameter("confirmPassword")).thenReturn("12345");
        when(request.getParameter("agree")).thenReturn("true");

        authServlet.service(request, response);

        verify(request).setAttribute(eq("error"), contains("Mật khẩu phải có ít nhất 6 ký tự"));
        verify(dispatcher).forward(request, response);
    }

    @Test
    public void testRegister_Fail_PasswordMismatch() throws Exception {
        when(request.getServletPath()).thenReturn("/register");
        when(request.getMethod()).thenReturn("POST");
        
        // 🔥 BỔ SUNG: Phải mock đủ các trường hợp lệ để vượt qua các vòng if đầu tiên
        when(request.getParameter("fullname")).thenReturn("Nguyen Van A");
        when(request.getParameter("email")).thenReturn("test@gmail.com");
        when(request.getParameter("phone")).thenReturn("0987654321");
        when(request.getParameter("address")).thenReturn("TP.HCM");
        
        // Cố tình nhập 2 mật khẩu khác nhau
        when(request.getParameter("password")).thenReturn("123456");
        when(request.getParameter("confirmPassword")).thenReturn("1234567"); 
        when(request.getParameter("agree")).thenReturn("true");

        authServlet.service(request, response);

        verify(request).setAttribute(eq("error"), contains("Xác nhận mật khẩu không khớp"));
        verify(dispatcher).forward(request, response);
    }
}