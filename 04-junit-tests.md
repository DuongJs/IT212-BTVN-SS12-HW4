# JUnit 5 + Mockito Test Code - API Đăng Ký Tài Khoản

## 1. Cấu trúc project giả định

```
src/
├── main/java/com/example/account/
│   ├── controller/
│   │   └── AccountController.java
│   ├── service/
│   │   └── AccountService.java
│   ├── repository/
│   │   └── AccountRepository.java
│   ├── model/
│   │   ├── Account.java
│   │   └── AccountRequest.java
│   └── exception/
│       ├── DuplicateEmailException.java
│       ├── DuplicatePhoneException.java
│       ├── DuplicateCitizenIdException.java
│       └── ValidationException.java
└── test/java/com/example/account/
    ├── AccountServiceTest.java
    └── AccountControllerTest.java
```

---

## 2. AccountServiceTest.java

```java
package com.example.account;

import com.example.account.exception.*;
import com.example.account.model.Account;
import com.example.account.model.AccountRequest;
import com.example.account.repository.AccountRepository;
import com.example.account.service.AccountService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("AccountService - Unit Tests")
class AccountServiceTest {

    @Mock
    private AccountRepository accountRepository;

    @InjectMocks
    private AccountService accountService;

    private AccountRequest validRequest;
    private Account savedAccount;

    @BeforeEach
    void setUp() {
        // Chuẩn bị dữ liệu test chung
        validRequest = new AccountRequest();
        validRequest.setFullName("Nguyễn Văn A");
        validRequest.setPhone("0912345678");
        validRequest.setEmail("nguyenvana@gmail.com");
        validRequest.setCitizenId("001234567890");

        savedAccount = new Account();
        savedAccount.setId(1L);
        savedAccount.setFullName("Nguyễn Văn A");
        savedAccount.setPhone("0912345678");
        savedAccount.setEmail("nguyenvana@gmail.com");
        savedAccount.setCitizenId("001234567890");
        savedAccount.setCreatedAt(LocalDateTime.now());
    }

    // ==================== POSITIVE TESTS ====================

    @Test
    @DisplayName("TC_SVC_01 - Đăng ký thành công với thông tin hợp lệ đầy đủ")
    void testRegister_Success() {
        // Giả lập repository không tìm thấy dữ liệu trùng lặp
        when(accountRepository.findByEmail(anyString())).thenReturn(Optional.empty());
        when(accountRepository.findByPhone(anyString())).thenReturn(Optional.empty());
        when(accountRepository.findByCitizenId(anyString())).thenReturn(Optional.empty());
        // Giả lập repository lưu thành công
        when(accountRepository.save(any(Account.class))).thenReturn(savedAccount);

        // Thực thi phương thức cần test
        Account result = accountService.register(validRequest);

        // Kiểm tra kết quả
        assertNotNull(result, "Kết quả không được null");
        assertEquals(1L, result.getId(), "ID phải là 1");
        assertEquals("Nguyễn Văn A", result.getFullName(), "Họ tên phải khớp");
        assertEquals("0912345678", result.getPhone(), "Số điện thoại phải khớp");
        assertEquals("nguyenvana@gmail.com", result.getEmail(), "Email phải khớp");
        assertEquals("001234567890", result.getCitizenId(), "CCCD phải khớp");
        assertNotNull(result.getCreatedAt(), "Ngày tạo không được null");

        // Xác minh repository đã được gọi đúng số lần
        verify(accountRepository, times(1)).findByEmail("nguyenvana@gmail.com");
        verify(accountRepository, times(1)).findByPhone("0912345678");
        verify(accountRepository, times(1)).findByCitizenId("001234567890");
        verify(accountRepository, times(1)).save(any(Account.class));
    }

    @Test
    @DisplayName("TC_SVC_02 - Đăng ký thành công với họ tên có dấu tiếng Việt và khoảng trắng")
    void testRegister_Success_VietnameseFullName() {
        AccountRequest request = new AccountRequest();
        request.setFullName("Trần Thị Bích Ngọc");
        request.setPhone("0987654321");
        request.setEmail("bichngoc@yahoo.com");
        request.setCitizenId("123456789012");

        when(accountRepository.findByEmail(anyString())).thenReturn(Optional.empty());
        when(accountRepository.findByPhone(anyString())).thenReturn(Optional.empty());
        when(accountRepository.findByCitizenId(anyString())).thenReturn(Optional.empty());

        Account saved = new Account();
        saved.setId(2L);
        saved.setFullName("Trần Thị Bích Ngọc");
        saved.setPhone("0987654321");
        saved.setEmail("bichngoc@yahoo.com");
        saved.setCitizenId("123456789012");
        saved.setCreatedAt(LocalDateTime.now());

        when(accountRepository.save(any(Account.class))).thenReturn(saved);

        Account result = accountService.register(request);

        assertNotNull(result);
        assertEquals("Trần Thị Bích Ngọc", result.getFullName());
        assertEquals("0987654321", result.getPhone());
    }

    // ==================== NEGATIVE TESTS: DUPLICATE ====================

    @Test
    @DisplayName("TC_SVC_03 - Đăng ký thất bại: email đã tồn tại trong hệ thống")
    void testRegister_DuplicateEmail() {
        // Giả lập email đã tồn tại
        when(accountRepository.findByEmail("nguyenvana@gmail.com"))
                .thenReturn(Optional.of(savedAccount));

        // Kiểm tra ngoại lệ được ném ra
        DuplicateEmailException exception = assertThrows(
                DuplicateEmailException.class,
                () -> accountService.register(validRequest),
                "Phải ném DuplicateEmailException khi email đã tồn tại"
        );

        assertEquals("DUPLICATE_EMAIL", exception.getErrorCode());
        assertTrue(exception.getMessage().contains("Email"));
    }

    @Test
    @DisplayName("TC_SVC_04 - Đăng ký thất bại: số điện thoại đã tồn tại trong hệ thống")
    void testRegister_DuplicatePhone() {
        // Giả lập phone đã tồn tại (email chưa tồn tại)
        when(accountRepository.findByEmail(anyString())).thenReturn(Optional.empty());
        when(accountRepository.findByPhone("0912345678"))
                .thenReturn(Optional.of(savedAccount));

        DuplicatePhoneException exception = assertThrows(
                DuplicatePhoneException.class,
                () -> accountService.register(validRequest),
                "Phải ném DuplicatePhoneException khi phone đã tồn tại"
        );

        assertEquals("DUPLICATE_PHONE", exception.getErrorCode());
        assertTrue(exception.getMessage().contains("điện thoại"));
    }

    @Test
    @DisplayName("TC_SVC_05 - Đăng ký thất bại: CCCD đã tồn tại trong hệ thống")
    void testRegister_DuplicateCitizenId() {
        // Giả lập citizenId đã tồn tại
        when(accountRepository.findByEmail(anyString())).thenReturn(Optional.empty());
        when(accountRepository.findByPhone(anyString())).thenReturn(Optional.empty());
        when(accountRepository.findByCitizenId("001234567890"))
                .thenReturn(Optional.of(savedAccount));

        DuplicateCitizenIdException exception = assertThrows(
                DuplicateCitizenIdException.class,
                () -> accountService.register(validRequest),
                "Phải ném DuplicateCitizenIdException khi CCCD đã tồn tại"
        );

        assertEquals("DUPLICATE_CITIZEN_ID", exception.getErrorCode());
        assertTrue(exception.getMessage().contains("CCCD"));
    }

    // ==================== NEGATIVE TESTS: VALIDATION ====================

    @Test
    @DisplayName("TC_SVC_06 - Đăng ký thất bại: email sai định dạng (thiếu @)")
    void testRegister_InvalidEmailFormat_MissingAt() {
        validRequest.setEmail("nguyenvana.gmail.com");

        ValidationException exception = assertThrows(
                ValidationException.class,
                () -> accountService.register(validRequest),
                "Phải ném ValidationException khi email sai định dạng"
        );

        assertTrue(exception.getMessage().contains("Email"));
        // Đảm bảo repository không được gọi save vì validation thất bại trước
        verify(accountRepository, never()).save(any(Account.class));
    }

    @Test
    @DisplayName("TC_SVC_07 - Đăng ký thất bại: email sai định dạng (thiếu domain)")
    void testRegister_InvalidEmailFormat_MissingDomain() {
        validRequest.setEmail("nguyenvana@");

        ValidationException exception = assertThrows(
                ValidationException.class,
                () -> accountService.register(validRequest)
        );

        assertTrue(exception.getMessage().contains("Email"));
        verify(accountRepository, never()).save(any(Account.class));
    }

    @Test
    @DisplayName("TC_SVC_08 - Đăng ký thất bại: email sai định dạng (chứa khoảng trắng)")
    void testRegister_InvalidEmailFormat_ContainsSpace() {
        validRequest.setEmail("nguyen vana@gmail.com");

        assertThrows(
                ValidationException.class,
                () -> accountService.register(validRequest)
        );
    }

    @Test
    @DisplayName("TC_SVC_09 - Đăng ký thất bại: phone sai định dạng (thiếu số, chỉ 9 chữ số)")
    void testRegister_InvalidPhoneFormat_TooShort() {
        validRequest.setPhone("091234567"); // 9 chữ số

        ValidationException exception = assertThrows(
                ValidationException.class,
                () -> accountService.register(validRequest)
        );

        assertTrue(exception.getMessage().contains("điện thoại") || exception.getMessage().contains("phone"));
    }

    @Test
    @DisplayName("TC_SVC_10 - Đăng ký thất bại: phone sai định dạng (chứa chữ cái)")
    void testRegister_InvalidPhoneFormat_ContainsLetter() {
        validRequest.setPhone("09123abc78");

        assertThrows(
                ValidationException.class,
                () -> accountService.register(validRequest)
        );
    }

    @Test
    @DisplayName("TC_SVC_11 - Đăng ký thất bại: phone sai định dạng (đầu số không hợp lệ)")
    void testRegister_InvalidPhoneFormat_WrongPrefix() {
        validRequest.setPhone("0212345678"); // Đầu số 02x

        assertThrows(
                ValidationException.class,
                () -> accountService.register(validRequest)
        );
    }

    @Test
    @DisplayName("TC_SVC_12 - Đăng ký thất bại: phone thừa số (11 chữ số)")
    void testRegister_InvalidPhoneFormat_TooLong() {
        validRequest.setPhone("09123456789"); // 11 chữ số

        assertThrows(
                ValidationException.class,
                () -> accountService.register(validRequest)
        );
    }

    @Test
    @DisplayName("TC_SVC_13 - Đăng ký thất bại: CCCD không đủ 12 số (11 số)")
    void testRegister_InvalidCitizenIdLength_TooShort() {
        validRequest.setCitizenId("00123456789"); // 11 chữ số

        ValidationException exception = assertThrows(
                ValidationException.class,
                () -> accountService.register(validRequest)
        );

        assertTrue(exception.getMessage().contains("CCCD") || exception.getMessage().contains("12"));
        verify(accountRepository, never()).save(any(Account.class));
    }

    @Test
    @DisplayName("TC_SVC_14 - Đăng ký thất bại: CCCD chứa chữ cái")
    void testRegister_InvalidCitizenId_ContainsLetter() {
        validRequest.setCitizenId("0012345678AB");

        assertThrows(
                ValidationException.class,
                () -> accountService.register(validRequest)
        );
    }

    @Test
    @DisplayName("TC_SVC_15 - Đăng ký thất bại: fullName để trống")
    void testRegister_EmptyFullName() {
        validRequest.setFullName("");

        ValidationException exception = assertThrows(
                ValidationException.class,
                () -> accountService.register(validRequest)
        );

        assertTrue(exception.getMessage().contains("Họ tên") || exception.getMessage().contains("trống"));
    }

    @Test
    @DisplayName("TC_SVC_16 - Đăng ký thất bại: fullName null")
    void testRegister_NullFullName() {
        validRequest.setFullName(null);

        assertThrows(
                ValidationException.class,
                () -> accountService.register(validRequest)
        );
    }

    @Test
    @DisplayName("TC_SVC_17 - Đăng ký thất bại: phone để trống")
    void testRegister_EmptyPhone() {
        validRequest.setPhone("");

        assertThrows(
                ValidationException.class,
                () -> accountService.register(validRequest)
        );
    }

    @Test
    @DisplayName("TC_SVC_18 - Đăng ký thất bại: email để trống")
    void testRegister_EmptyEmail() {
        validRequest.setEmail("");

        assertThrows(
                ValidationException.class,
                () -> accountService.register(validRequest)
        );
    }

    // ==================== BOUNDARY TESTS ====================

    @Test
    @DisplayName("TC_SVC_19 - Đăng ký thất bại: fullName 1 ký tự (dưới giới hạn 2)")
    void testRegister_FullNameTooShort() {
        validRequest.setFullName("A");

        ValidationException exception = assertThrows(
                ValidationException.class,
                () -> accountService.register(validRequest)
        );

        assertTrue(exception.getMessage().contains("ít nhất") || exception.getMessage().contains("2"));
    }

    @Test
    @DisplayName("TC_SVC_20 - Đăng ký thất bại: fullName vượt quá 100 ký tự")
    void testRegister_FullNameTooLong() {
        // Tạo chuỗi 101 ký tự
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 101; i++) {
            sb.append("A");
        }
        validRequest.setFullName(sb.toString());

        ValidationException exception = assertThrows(
                ValidationException.class,
                () -> accountService.register(validRequest)
        );

        assertTrue(exception.getMessage().contains("vượt quá") || exception.getMessage().contains("100"));
    }

    @Test
    @DisplayName("TC_SVC_21 - Đăng ký thành công: fullName đúng 100 ký tự (giới hạn trên)")
    void testRegister_FullName_MaxLength() {
        // Tạo chuỗi đúng 100 ký tự
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 100; i++) {
            sb.append("A");
        }
        String longName = sb.toString();

        AccountRequest request = new AccountRequest();
        request.setFullName(longName);
        request.setPhone("0912345678");
        request.setEmail("boundary@gmail.com");
        request.setCitizenId("001234567890");

        when(accountRepository.findByEmail(anyString())).thenReturn(Optional.empty());
        when(accountRepository.findByPhone(anyString())).thenReturn(Optional.empty());
        when(accountRepository.findByCitizenId(anyString())).thenReturn(Optional.empty());

        Account saved = new Account();
        saved.setId(10L);
        saved.setFullName(longName);
        saved.setPhone("0912345678");
        saved.setEmail("boundary@gmail.com");
        saved.setCitizenId("001234567890");
        saved.setCreatedAt(LocalDateTime.now());

        when(accountRepository.save(any(Account.class))).thenReturn(saved);

        Account result = accountService.register(request);

        assertNotNull(result);
        assertEquals(100, result.getFullName().length(), "Độ dài fullName phải là 100");
    }

    @Test
    @DisplayName("TC_SVC_22 - Đăng ký thất bại: fullName chỉ chứa khoảng trắng")
    void testRegister_FullName_OnlyWhitespace() {
        validRequest.setFullName("     ");

        assertThrows(
                ValidationException.class,
                () -> accountService.register(validRequest)
        );
    }

    @Test
    @DisplayName("TC_SVC_23 - Đăng ký thất bại: CCCD thừa số (13 chữ số)")
    void testRegister_InvalidCitizenIdLength_TooLong() {
        validRequest.setCitizenId("0012345678901"); // 13 chữ số

        assertThrows(
                ValidationException.class,
                () -> accountService.register(validRequest)
        );
    }

    @Test
    @DisplayName("TC_SVC_24 - Đăng ký thành công với fullName có khoảng trắng thừa (đã trim)")
    void testRegister_Success_TrimmedFullName() {
        AccountRequest request = new AccountRequest();
        request.setFullName("  Nguyễn Văn A  ");
        request.setPhone("0912345678");
        request.setEmail("nguyenvana@gmail.com");
        request.setCitizenId("001234567890");

        when(accountRepository.findByEmail(anyString())).thenReturn(Optional.empty());
        when(accountRepository.findByPhone(anyString())).thenReturn(Optional.empty());
        when(accountRepository.findByCitizenId(anyString())).thenReturn(Optional.empty());
        when(accountRepository.save(any(Account.class))).thenReturn(savedAccount);

        Account result = accountService.register(request);

        assertNotNull(result);
        assertEquals("Nguyễn Văn A", result.getFullName(),
                "Họ tên phải được trim khoảng trắng đầu/cuối");
    }
}
```

---

## 3. AccountControllerTest.java

```java
package com.example.account;

import com.example.account.controller.AccountController;
import com.example.account.exception.*;
import com.example.account.model.Account;
import com.example.account.model.AccountRequest;
import com.example.account.service.AccountService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AccountController.class)
@DisplayName("AccountController - Integration Tests (MockMvc)")
class AccountControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AccountService accountService;

    @Autowired
    private ObjectMapper objectMapper;

    private AccountRequest validRequest;
    private Account savedAccount;

    @BeforeEach
    void setUp() {
        // Chuẩn bị dữ liệu test chung
        validRequest = new AccountRequest();
        validRequest.setFullName("Nguyễn Văn A");
        validRequest.setPhone("0912345678");
        validRequest.setEmail("nguyenvana@gmail.com");
        validRequest.setCitizenId("001234567890");

        savedAccount = new Account();
        savedAccount.setId(1L);
        savedAccount.setFullName("Nguyễn Văn A");
        savedAccount.setPhone("0912345678");
        savedAccount.setEmail("nguyenvana@gmail.com");
        savedAccount.setCitizenId("001234567890");
        savedAccount.setCreatedAt(LocalDateTime.of(2026, 7, 2, 10, 0, 0));
    }

    // ==================== POSITIVE TESTS ====================

    @Test
    @DisplayName("TC_CTL_01 - POST /api/accounts/register - Đăng ký thành công trả về 201 Created")
    void testRegister_Success() throws Exception {
        // Giả lập service xử lý thành công
        when(accountService.register(any(AccountRequest.class))).thenReturn(savedAccount);

        // Gửi request và kiểm tra response
        mockMvc.perform(post("/api/accounts/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validRequest)))
                .andExpect(status().isCreated())                      // 201 Created
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(1))                // Kiểm tra id
                .andExpect(jsonPath("$.fullName").value("Nguyễn Văn A"))  // Kiểm tra họ tên
                .andExpect(jsonPath("$.phone").value("0912345678"))  // Kiểm tra phone
                .andExpect(jsonPath("$.email").value("nguyenvana@gmail.com")) // Kiểm tra email
                .andExpect(jsonPath("$.citizenId").value("001234567890"))  // Kiểm tra CCCD
                .andExpect(jsonPath("$.createdAt").exists());        // Kiểm tra createdAt có tồn tại

        // Xác minh service được gọi đúng 1 lần
        verify(accountService, times(1)).register(any(AccountRequest.class));
    }

    @Test
    @DisplayName("TC_CTL_02 - POST /api/accounts/register - Đăng ký thành công với họ tên tiếng Việt")
    void testRegister_Success_VietnameseName() throws Exception {
        AccountRequest request = new AccountRequest();
        request.setFullName("Trần Thị Bích Ngọc");
        request.setPhone("0987654321");
        request.setEmail("bichngoc@yahoo.com");
        request.setCitizenId("123456789012");

        Account saved = new Account();
        saved.setId(2L);
        saved.setFullName("Trần Thị Bích Ngọc");
        saved.setPhone("0987654321");
        saved.setEmail("bichngoc@yahoo.com");
        saved.setCitizenId("123456789012");
        saved.setCreatedAt(LocalDateTime.now());

        when(accountService.register(any(AccountRequest.class))).thenReturn(saved);

        mockMvc.perform(post("/api/accounts/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.fullName").value("Trần Thị Bích Ngọc"));
    }

    // ==================== NEGATIVE TESTS: VALIDATION FAILED ====================

    @Test
    @DisplayName("TC_CTL_03 - POST /api/accounts/register - Thiếu fullName trả về 400 Bad Request")
    void testRegister_MissingFullName() throws Exception {
        // Request thiếu fullName
        String requestBody = """
                {
                    "phone": "0912345678",
                    "email": "test@gmail.com",
                    "citizenId": "001234567890"
                }
                """;

        mockMvc.perform(post("/api/accounts/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest())  // 400 Bad Request
                .andExpect(jsonPath("$.errorCode").exists())
                .andExpect(jsonPath("$.message").exists());
    }

    @Test
    @DisplayName("TC_CTL_04 - POST /api/accounts/register - fullName rỗng trả về 400 Bad Request")
    void testRegister_EmptyFullName() throws Exception {
        String requestBody = """
                {
                    "fullName": "",
                    "phone": "0912345678",
                    "email": "test@gmail.com",
                    "citizenId": "001234567890"
                }
                """;

        mockMvc.perform(post("/api/accounts/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("TC_CTL_05 - POST /api/accounts/register - Email sai định dạng trả về 400 Bad Request")
    void testRegister_InvalidEmail() throws Exception {
        // Giả lập service ném ValidationException khi email sai định dạng
        when(accountService.register(any(AccountRequest.class)))
                .thenThrow(new ValidationException("Email không đúng định dạng"));

        String requestBody = """
                {
                    "fullName": "Nguyễn Văn A",
                    "phone": "0912345678",
                    "email": "nguyenvana.gmail.com",
                    "citizenId": "001234567890"
                }
                """;

        mockMvc.perform(post("/api/accounts/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest())  // 400 Bad Request
                .andExpect(jsonPath("$.errorCode").exists())
                .andExpect(jsonPath("$.message").value("Email không đúng định dạng"));
    }

    @Test
    @DisplayName("TC_CTL_06 - POST /api/accounts/register - Phone sai định dạng trả về 400 Bad Request")
    void testRegister_InvalidPhone() throws Exception {
        // Giả lập service ném ValidationException khi phone sai định dạng
        when(accountService.register(any(AccountRequest.class)))
                .thenThrow(new ValidationException("Số điện thoại không đúng định dạng"));

        String requestBody = """
                {
                    "fullName": "Nguyễn Văn A",
                    "phone": "0912-345-678",
                    "email": "test@gmail.com",
                    "citizenId": "001234567890"
                }
                """;

        mockMvc.perform(post("/api/accounts/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("TC_CTL_07 - POST /api/accounts/register - CCCD không đủ 12 số trả về 400 Bad Request")
    void testRegister_InvalidCitizenId() throws Exception {
        when(accountService.register(any(AccountRequest.class)))
                .thenThrow(new ValidationException("CCCD phải có đúng 12 chữ số"));

        String requestBody = """
                {
                    "fullName": "Nguyễn Văn A",
                    "phone": "0912345678",
                    "email": "test@gmail.com",
                    "citizenId": "00123456789"
                }
                """;

        mockMvc.perform(post("/api/accounts/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("CCCD phải có đúng 12 chữ số"));
    }

    @Test
    @DisplayName("TC_CTL_08 - POST /api/accounts/register - Body rỗng trả về 400 Bad Request")
    void testRegister_EmptyBody() throws Exception {
        mockMvc.perform(post("/api/accounts/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());
    }

    // ==================== NEGATIVE TESTS: DUPLICATE ====================

    @Test
    @DisplayName("TC_CTL_09 - POST /api/accounts/register - Email trùng lặp trả về 409 Conflict")
    void testRegister_DuplicateEmail() throws Exception {
        // Giả lập service ném DuplicateEmailException
        when(accountService.register(any(AccountRequest.class)))
                .thenThrow(new DuplicateEmailException("Email đã tồn tại trong hệ thống"));

        mockMvc.perform(post("/api/accounts/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validRequest)))
                .andExpect(status().isConflict())  // 409 Conflict
                .andExpect(jsonPath("$.errorCode").value("DUPLICATE_EMAIL"))
                .andExpect(jsonPath("$.message").value("Email đã tồn tại trong hệ thống"));
    }

    @Test
    @DisplayName("TC_CTL_10 - POST /api/accounts/register - Phone trùng lặp trả về 409 Conflict")
    void testRegister_DuplicatePhone() throws Exception {
        // Giả lập service ném DuplicatePhoneException
        when(accountService.register(any(AccountRequest.class)))
                .thenThrow(new DuplicatePhoneException("Số điện thoại đã tồn tại trong hệ thống"));

        mockMvc.perform(post("/api/accounts/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validRequest)))
                .andExpect(status().isConflict())  // 409 Conflict
                .andExpect(jsonPath("$.errorCode").value("DUPLICATE_PHONE"))
                .andExpect(jsonPath("$.message").value("Số điện thoại đã tồn tại trong hệ thống"));
    }

    @Test
    @DisplayName("TC_CTL_11 - POST /api/accounts/register - CCCD trùng lặp trả về 409 Conflict")
    void testRegister_DuplicateCitizenId() throws Exception {
        // Giả lập service ném DuplicateCitizenIdException
        when(accountService.register(any(AccountRequest.class)))
                .thenThrow(new DuplicateCitizenIdException("CCCD đã tồn tại trong hệ thống"));

        mockMvc.perform(post("/api/accounts/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validRequest)))
                .andExpect(status().isConflict())  // 409 Conflict
                .andExpect(jsonPath("$.errorCode").value("DUPLICATE_CITIZEN_ID"))
                .andExpect(jsonPath("$.message").value("CCCD đã tồn tại trong hệ thống"));
    }

    // ==================== BOUNDARY TESTS ====================

    @Test
    @DisplayName("TC_CTL_12 - POST /api/accounts/register - FullName 1 ký tự trả về 400 Bad Request")
    void testRegister_FullNameTooShort() throws Exception {
        when(accountService.register(any(AccountRequest.class)))
                .thenThrow(new ValidationException("Họ tên phải có ít nhất 2 ký tự"));

        String requestBody = """
                {
                    "fullName": "A",
                    "phone": "0912345678",
                    "email": "test@gmail.com",
                    "citizenId": "001234567890"
                }
                """;

        mockMvc.perform(post("/api/accounts/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("TC_CTL_13 - POST /api/accounts/register - FullName vượt quá 100 ký tự trả về 400 Bad Request")
    void testRegister_FullNameTooLong() throws Exception {
        when(accountService.register(any(AccountRequest.class)))
                .thenThrow(new ValidationException("Họ tên không được vượt quá 100 ký tự"));

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 101; i++) {
            sb.append("A");
        }

        String requestBody = String.format("""
                {
                    "fullName": "%s",
                    "phone": "0912345678",
                    "email": "test@gmail.com",
                    "citizenId": "001234567890"
                }
                """, sb.toString());

        mockMvc.perform(post("/api/accounts/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("TC_CTL_14 - POST /api/accounts/register - Content-Type không phải JSON trả về 415")
    void testRegister_InvalidContentType() throws Exception {
        mockMvc.perform(post("/api/accounts/register")
                        .contentType(MediaType.TEXT_PLAIN)
                        .content("fullName=Nguyen Van A"))
                .andExpect(status().isUnsupportedMediaType());  // 415 Unsupported Media Type
    }

    @Test
    @DisplayName("TC_CTL_15 - POST /api/accounts/register - Phone chứa chữ cái trả về 400 Bad Request")
    void testRegister_PhoneContainsLetter() throws Exception {
        when(accountService.register(any(AccountRequest.class)))
                .thenThrow(new ValidationException("Số điện thoại không đúng định dạng"));

        String requestBody = """
                {
                    "fullName": "Nguyễn Văn A",
                    "phone": "09123abc78",
                    "email": "test@gmail.com",
                    "citizenId": "001234567890"
                }
                """;

        mockMvc.perform(post("/api/accounts/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("TC_CTL_16 - POST /api/accounts/register - CCCD chứa chữ cái trả về 400 Bad Request")
    void testRegister_CitizenIdContainsLetter() throws Exception {
        when(accountService.register(any(AccountRequest.class)))
                .thenThrow(new ValidationException("CCCD chỉ được chứa chữ số"));

        String requestBody = """
                {
                    "fullName": "Nguyễn Văn A",
                    "phone": "0912345678",
                    "email": "test@gmail.com",
                    "citizenId": "0012345678AB"
                }
                """;

        mockMvc.perform(post("/api/accounts/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("TC_CTL_17 - POST /api/accounts/register - Phone đầu số không hợp lệ (02x) trả về 400")
    void testRegister_PhoneWrongPrefix() throws Exception {
        when(accountService.register(any(AccountRequest.class)))
                .thenThrow(new ValidationException("Số điện thoại không đúng định dạng"));

        String requestBody = """
                {
                    "fullName": "Nguyễn Văn A",
                    "phone": "0212345678",
                    "email": "test@gmail.com",
                    "citizenId": "001234567890"
                }
                """;

        mockMvc.perform(post("/api/accounts/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest());
    }
}
```

---

## 4. Các file hỗ trợ (Model & Exception)

### AccountRequest.java

```java
package com.example.account.model;

import jakarta.validation.constraints.*;

public class AccountRequest {

    @NotBlank(message = "Họ tên không được để trống")
    @Size(min = 2, max = 100, message = "Họ tên phải có từ 2 đến 100 ký tự")
    @Pattern(regexp = "^[\\p{L} ]+$", message = "Họ tên chỉ được chứa chữ cái và khoảng trắng")
    private String fullName;

    @NotBlank(message = "Số điện thoại không được để trống")
    @Pattern(regexp = "^(03|05|07|08|09)\\d{8}$", message = "Số điện thoại không đúng định dạng")
    private String phone;

    @NotBlank(message = "Email không được để trống")
    @Email(message = "Email không đúng định dạng")
    @Size(max = 255, message = "Email không được vượt quá 255 ký tự")
    private String email;

    @NotBlank(message = "CCCD không được để trống")
    @Pattern(regexp = "^\\d{12}$", message = "CCCD phải có đúng 12 chữ số")
    private String citizenId;

    // Constructors
    public AccountRequest() {}

    public AccountRequest(String fullName, String phone, String email, String citizenId) {
        this.fullName = fullName;
        this.phone = phone;
        this.email = email;
        this.citizenId = citizenId;
    }

    // Getters and Setters
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getCitizenId() { return citizenId; }
    public void setCitizenId(String citizenId) { this.citizenId = citizenId; }
}
```

### Account.java

```java
package com.example.account.model;

import java.time.LocalDateTime;

public class Account {
    private Long id;
    private String fullName;
    private String phone;
    private String email;
    private String citizenId;
    private LocalDateTime createdAt;

    // Constructors
    public Account() {}

    public Account(Long id, String fullName, String phone, String email, String citizenId, LocalDateTime createdAt) {
        this.id = id;
        this.fullName = fullName;
        this.phone = phone;
        this.email = email;
        this.citizenId = citizenId;
        this.createdAt = createdAt;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getCitizenId() { return citizenId; }
    public void setCitizenId(String citizenId) { this.citizenId = citizenId; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
```

### Exception classes

```java
// DuplicateEmailException.java
package com.example.account.exception;

public class DuplicateEmailException extends RuntimeException {
    private final String errorCode = "DUPLICATE_EMAIL";

    public DuplicateEmailException(String message) {
        super(message);
    }

    public String getErrorCode() { return errorCode; }
}

// DuplicatePhoneException.java
package com.example.account.exception;

public class DuplicatePhoneException extends RuntimeException {
    private final String errorCode = "DUPLICATE_PHONE";

    public DuplicatePhoneException(String message) {
        super(message);
    }

    public String getErrorCode() { return errorCode; }
}

// DuplicateCitizenIdException.java
package com.example.account.exception;

public class DuplicateCitizenIdException extends RuntimeException {
    private final String errorCode = "DUPLICATE_CITIZEN_ID";

    public DuplicateCitizenIdException(String message) {
        super(message);
    }

    public String getErrorCode() { return errorCode; }
}

// ValidationException.java
package com.example.account.exception;

public class ValidationException extends RuntimeException {
    private final String errorCode = "VALIDATION_ERROR";

    public ValidationException(String message) {
        super(message);
    }

    public String getErrorCode() { return errorCode; }
}
```

---

## 5. Cấu hình Maven (pom.xml) - dependencies cần thiết

```xml
<dependencies>
    <!-- Spring Boot Starter Web -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-web</artifactId>
    </dependency>

    <!-- Spring Boot Starter Validation -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-validation</artifactId>
    </dependency>

    <!-- Spring Boot Starter Test -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-test</artifactId>
        <scope>test</scope>
    </dependency>

    <!-- JUnit 5 (đã có trong spring-boot-starter-test) -->
    <!-- Mockito (đã có trong spring-boot-starter-test) -->
    <!-- MockMvc (đã có trong spring-boot-starter-test) -->
</dependencies>
```

---

## 6. Hướng dẫn chạy test

```bash
# Chạy tất cả test
mvn test

# Chạy riêng AccountServiceTest
mvn test -Dtest=AccountServiceTest

# Chạy riêng AccountControllerTest
mvn test -Dtest=AccountControllerTest

# Chạy test với báo cáo chi tiết
mvn test -Dtest=AccountServiceTest,AccountControllerTest
```
