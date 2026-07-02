package com.banking.api;

import com.banking.api.controller.AccountController;
import com.banking.api.exception.*;
import com.banking.api.model.Account;
import com.banking.api.model.AccountRequest;
import com.banking.api.service.AccountService;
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
