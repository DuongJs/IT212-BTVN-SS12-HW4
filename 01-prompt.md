# Prompt: Sinh Test Case, Mock Data CSV và JUnit Test cho API Đăng Ký Tài Khoản

## Yêu cầu tổng quan

Bạn là một QA Engineer / Developer có kinh nghiệm. Hãy thực hiện các nhiệm vụ sau cho **API đăng ký tài khoản** (Account Registration API):

**Thông tin API:**
- **Endpoint:** `POST /api/accounts/register`
- **Input (JSON body):**
  - `fullName` (String, required, 2-100 ký tự, chỉ chứa chữ cái và khoảng trắng)
  - `phone` (String, required, đúng định dạng số điện thoại Việt Nam: 10 chữ số, bắt đầu bằng 03x, 05x, 07x, 08x, 09x)
  - `email` (String, required, đúng định dạng email, tối đa 255 ký tự)
  - `citizenId` (String, required, đúng 12 chữ số)
- **Business Rules:**
  - Email phải là duy nhất trong hệ thống
  - Phone phải là duy nhất trong hệ thống
  - CitizenId phải là duy nhất trong hệ thống
  - Các trường không được để trống hoặc chỉ chứa khoảng trắng
- **Output thành công (201 Created):**
  ```json
  {
    "id": 1,
    "fullName": "Nguyễn Văn A",
    "phone": "0912345678",
    "email": "nguyenvana@gmail.com",
    "citizenId": "001234567890",
    "createdAt": "2026-07-02T10:00:00Z"
  }
  ```
- **Output lỗi (400/409):**
  ```json
  {
    "errorCode": "DUPLICATE_EMAIL",
    "message": "Email đã tồn tại trong hệ thống"
  }
  ```

---

## Nhiệm vụ 1: Sinh Test Cases

Tạo bảng danh sách Test Case dạng **markdown table**, bao gồm các cột: `ID`, `Mô tả`, `Input data`, `Expected result`, `Loại`.

Yêu cầu:
- **Positive Test Cases (ít nhất 5):** các trường hợp đầu vào hợp lệ, đầy đủ, đúng định dạng.
- **Negative Test Cases (ít nhất 10):** để trống từng trường, sai định dạng email (thiếu @, thiếu domain, ký tự đặc biệt...), sai định dạng phone (thiếu số, thừa số, đầu số không hợp lệ...), citizenId không đủ 12 số, chứa chữ cái, trùng lặp email/phone/citizenId, fullName quá ngắn/quá dài.
- **Boundary Test Cases (ít nhất 5):** chuỗi fullName dài 1 ký tự, 100 ký tự, 101 ký tự; email dài 255 ký tự; citizenId bắt đầu bằng số 0; ký tự đặc biệt trong fullName; khoảng trắng ở đầu/cuối.

Mỗi test case cần có input data cụ thể và expected result rõ ràng (HTTP status code + message/body).

---

## Nhiệm vụ 2: Sinh Mock Data CSV

Tạo file CSV chứa **50 dòng dữ liệu khách hàng giả lập** với các cột: `fullName,phone,email,citizenId`.

Yêu cầu:
- Tên đầy đủ bằng **tiếng Việt có dấu**, đa dạng vùng miền (họ Nguyễn, Trần, Lê, Phạm, Hoàng, Bùi, Đặng, Đỗ, Ngô, Dương...).
- Số điện thoại đúng **định dạng Việt Nam**: đầu số 03x, 05x, 07x, 08x, 09x, đủ 10 chữ số, không trùng lặp.
- Email đa dạng nhà cung cấp: `@gmail.com`, `@yahoo.com`, `@outlook.com`, `@hotmail.com`, `@fpt.edu.vn`, `@company.vn`...
- CitizenId: **12 chữ số hợp lệ**, không trùng lặp.

---

## Nhiệm vụ 3: Sinh JUnit Test Code

Viết mã nguồn **JUnit 5 + Mockito** test cho các class sau:

### 3.1 AccountServiceTest

Test các method của service layer:
- `testRegister_Success`: đăng ký thành công với đầy đủ thông tin hợp lệ
- `testRegister_DuplicateEmail`: đăng ký với email đã tồn tại, expect ném `DuplicateEmailException`
- `testRegister_DuplicatePhone`: đăng ký với phone đã tồn tại, expect ném `DuplicatePhoneException`
- `testRegister_DuplicateCitizenId`: đăng ký với citizenId đã tồn tại, expect ném `DuplicateCitizenIdException`
- `testRegister_InvalidEmailFormat`: email sai định dạng, expect ném `ValidationException`
- `testRegister_InvalidPhoneFormat`: phone sai định dạng, expect ném `ValidationException`
- `testRegister_InvalidCitizenIdLength`: citizenId không đủ 12 số, expect ném `ValidationException`
- `testRegister_EmptyFullName`: fullName rỗng, expect ném `ValidationException`
- `testRegister_FullNameTooShort`: fullName 1 ký tự, expect ném `ValidationException`
- `testRegister_FullNameTooLong`: fullName 101 ký tự, expect ném `ValidationException`

### 3.2 AccountControllerTest

Test các endpoint của controller layer (dùng MockMvc):
- `testRegister_Success`: POST /api/accounts/register - thành công, trả về 201 Created
- `testRegister_MissingRequiredFields`: thiếu trường bắt buộc, trả về 400 Bad Request
- `testRegister_InvalidEmail`: email sai định dạng, trả về 400 Bad Request
- `testRegister_DuplicateEmail`: email trùng lặp, trả về 409 Conflict
- `testRegister_DuplicatePhone`: phone trùng lặp, trả về 409 Conflict

---

## Yêu cầu chung

- Mỗi test method **phải có comment tiếng Việt** mô tả mục đích test.
- Code đầy đủ imports, annotations, assertions - sẵn sàng copy-paste chạy được.
- Sử dụng các annotation: `@Test`, `@DisplayName`, `@ExtendWith(MockitoExtension.class)`, `@Mock`, `@InjectMocks`, `@WebMvcTest`.
- Sử dụng `assertThrows`, `assertEquals`, `assertNotNull` để verify kết quả.
- Mock data đủ realistic để bài tập có tính thực tiễn cao.
