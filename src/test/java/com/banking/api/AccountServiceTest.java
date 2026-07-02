package com.banking.api;

import com.banking.api.exception.*;
import com.banking.api.model.Account;
import com.banking.api.model.AccountRequest;
import com.banking.api.repository.AccountRepository;
import com.banking.api.service.AccountService;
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
