# Test Cases - API Đăng Ký Tài Khoản (POST /api/accounts/register)

## Positive Test Cases

| ID | Mô tả | Input data | Expected result | Loại |
|----|-------|------------|-----------------|------|
| P01 | Đăng ký thành công với đầy đủ thông tin hợp lệ | `{"fullName":"Nguyễn Văn A","phone":"0912345678","email":"nguyenvana@gmail.com","citizenId":"001234567890"}` | 201 Created. Body chứa id, fullName, phone, email, citizenId, createdAt | Positive |
| P02 | Đăng ký thành công với họ tên có dấu đầy đủ (3 từ) | `{"fullName":"Trần Thị Bích Ngọc","phone":"0987654321","email":"bichngoc.tran@yahoo.com","citizenId":"123456789012"}` | 201 Created. Body trả về đúng fullName đã gửi lên | Positive |
| P03 | Đăng ký thành công với email @outlook.com | `{"fullName":"Lê Văn Bình","phone":"0356789123","email":"levanbinh@outlook.com","citizenId":"234567890123"}` | 201 Created | Positive |
| P04 | Đăng ký thành công với đầu số 08x | `{"fullName":"Phạm Thị Dung","phone":"0812345678","email":"phamthidung@gmail.com","citizenId":"345678901234"}` | 201 Created | Positive |
| P05 | Đăng ký thành công với đầu số 03x và họ tên dài 2 từ | `{"fullName":"Hoàng Nam","phone":"0345678901","email":"hoangnam@fpt.edu.vn","citizenId":"456789012345"}` | 201 Created | Positive |
| P06 | Đăng ký thành công với citizenId bắt đầu bằng số 0 | `{"fullName":"Đặng Thu Hà","phone":"0765432109","email":"thuha.dang@company.vn","citizenId":"000123456789"}` | 201 Created | Positive |
| P07 | Đăng ký thành công với fullName dài 100 ký tự (đúng giới hạn) | `{"fullName":"Nguyễn Thị A B C D E F G H I J K L M N O P Q R S T U V X Y Z Một Hai Ba Bốn Năm Sáu Bảy Tám Chín Mười","phone":"0523456789","email":"boundary100@gmail.com","citizenId":"567890123456"}` | 201 Created | Positive |
| P08 | Đăng ký thành công với đầu số 05x | `{"fullName":"Bùi Văn Cường","phone":"0567891234","email":"vancuong@gmail.com","citizenId":"678901234567"}` | 201 Created | Positive |
| P09 | Đăng ký thành công với đầu số 07x | `{"fullName":"Ngô Minh Tuấn","phone":"0798765432","email":"minhtuan.ngo@hotmail.com","citizenId":"789012345678"}` | 201 Created | Positive |
| P10 | Đăng ký thành công với email có dấu chấm trong phần local | `{"fullName":"Dương Thị Lan","phone":"0876543210","email":"thi.lan.duong@domain.co.vn","citizenId":"890123456789"}` | 201 Created | Positive |

---

## Negative Test Cases

| ID | Mô tả | Input data | Expected result | Loại |
|----|-------|------------|-----------------|------|
| N01 | fullName để trống | `{"fullName":"","phone":"0912345678","email":"test@gmail.com","citizenId":"001234567890"}` | 400 Bad Request. Message: "Họ tên không được để trống" | Negative |
| N02 | fullName chỉ chứa khoảng trắng | `{"fullName":"   ","phone":"0912345678","email":"test@gmail.com","citizenId":"001234567890"}` | 400 Bad Request. Message: "Họ tên không được để trống" | Negative |
| N03 | phone để trống | `{"fullName":"Nguyễn Văn A","phone":"","email":"test@gmail.com","citizenId":"001234567890"}` | 400 Bad Request. Message: "Số điện thoại không được để trống" | Negative |
| N04 | email để trống | `{"fullName":"Nguyễn Văn A","phone":"0912345678","email":"","citizenId":"001234567890"}` | 400 Bad Request. Message: "Email không được để trống" | Negative |
| N05 | citizenId để trống | `{"fullName":"Nguyễn Văn A","phone":"0912345678","email":"test@gmail.com","citizenId":""}` | 400 Bad Request. Message: "CCCD không được để trống" | Negative |
| N06 | Email sai định dạng - thiếu @ | `{"fullName":"Nguyễn Văn A","phone":"0912345678","email":"nguyenvana.gmail.com","citizenId":"001234567890"}` | 400 Bad Request. Message: "Email không đúng định dạng" | Negative |
| N07 | Email sai định dạng - thiếu domain | `{"fullName":"Nguyễn Văn A","phone":"0912345678","email":"nguyenvana@","citizenId":"001234567890"}` | 400 Bad Request. Message: "Email không đúng định dạng" | Negative |
| N08 | Email sai định dạng - thiếu phần local | `{"fullName":"Nguyễn Văn A","phone":"0912345678","email":"@gmail.com","citizenId":"001234567890"}` | 400 Bad Request. Message: "Email không đúng định dạng" | Negative |
| N09 | Email sai định dạng - có khoảng trắng | `{"fullName":"Nguyễn Văn A","phone":"0912345678","email":"nguyen vana@gmail.com","citizenId":"001234567890"}` | 400 Bad Request. Message: "Email không đúng định dạng" | Negative |
| N10 | Phone sai định dạng - thiếu số (9 chữ số) | `{"fullName":"Nguyễn Văn A","phone":"091234567","email":"test@gmail.com","citizenId":"001234567890"}` | 400 Bad Request. Message: "Số điện thoại không đúng định dạng" | Negative |
| N11 | Phone sai định dạng - thừa số (11 chữ số) | `{"fullName":"Nguyễn Văn A","phone":"09123456789","email":"test@gmail.com","citizenId":"001234567890"}` | 400 Bad Request. Message: "Số điện thoại không đúng định dạng" | Negative |
| N12 | Phone sai định dạng - đầu số không hợp lệ (02x) | `{"fullName":"Nguyễn Văn A","phone":"0212345678","email":"test@gmail.com","citizenId":"001234567890"}` | 400 Bad Request. Message: "Số điện thoại không đúng định dạng" | Negative |
| N13 | Phone sai định dạng - chứa chữ cái | `{"fullName":"Nguyễn Văn A","phone":"09123abc78","email":"test@gmail.com","citizenId":"001234567890"}` | 400 Bad Request. Message: "Số điện thoại không đúng định dạng" | Negative |
| N14 | Phone sai định dạng - chứa ký tự đặc biệt | `{"fullName":"Nguyễn Văn A","phone":"0912-345-678","email":"test@gmail.com","citizenId":"001234567890"}` | 400 Bad Request. Message: "Số điện thoại không đúng định dạng" | Negative |
| N15 | citizenId không đủ 12 số (11 số) | `{"fullName":"Nguyễn Văn A","phone":"0912345678","email":"test@gmail.com","citizenId":"00123456789"}` | 400 Bad Request. Message: "CCCD phải có đúng 12 chữ số" | Negative |
| N16 | citizenId thừa số (13 số) | `{"fullName":"Nguyễn Văn A","phone":"0912345678","email":"test@gmail.com","citizenId":"0012345678901"}` | 400 Bad Request. Message: "CCCD phải có đúng 12 chữ số" | Negative |
| N17 | citizenId chứa chữ cái | `{"fullName":"Nguyễn Văn A","phone":"0912345678","email":"test@gmail.com","citizenId":"0012345678AB"}` | 400 Bad Request. Message: "CCCD chỉ được chứa chữ số" | Negative |
| N18 | Email đã tồn tại (trùng lặp) | `{"fullName":"Trần Văn B","phone":"0988777666","email":"nguyenvana@gmail.com","citizenId":"012345678901"}` | 409 Conflict. errorCode: "DUPLICATE_EMAIL" | Negative |
| N19 | Phone đã tồn tại (trùng lặp) | `{"fullName":"Lê Thị C","phone":"0912345678","email":"lethic@gmail.com","citizenId":"098765432109"}` | 409 Conflict. errorCode: "DUPLICATE_PHONE" | Negative |
| N20 | citizenId đã tồn tại (trùng lặp) | `{"fullName":"Phạm Văn D","phone":"0977555444","email":"phamvand@gmail.com","citizenId":"001234567890"}` | 409 Conflict. errorCode: "DUPLICATE_CITIZEN_ID" | Negative |
| N21 | fullName chứa số | `{"fullName":"Nguyễn Văn A123","phone":"0912345678","email":"test123@gmail.com","citizenId":"001234567890"}` | 400 Bad Request. Message: "Họ tên chỉ được chứa chữ cái" | Negative |
| N22 | fullName chứa ký tự đặc biệt | `{"fullName":"Nguyễn@Văn#A","phone":"0912345678","email":"test456@gmail.com","citizenId":"112233445566"}` | 400 Bad Request. Message: "Họ tên chỉ được chứa chữ cái" | Negative |
| N23 | Phone số bắt đầu bằng 00 | `{"fullName":"Vũ Minh Hải","phone":"0012345678","email":"minhhai@gmail.com","citizenId":"223344556677"}` | 400 Bad Request. Message: "Số điện thoại không đúng định dạng" | Negative |
| N24 | Tất cả các trường đều thiếu (body rỗng) | `{}` | 400 Bad Request. Danh sách lỗi cho tất cả các trường | Negative |
| N25 | Content-Type không phải JSON | Body: form data hoặc plain text | 415 Unsupported Media Type | Negative |

---

## Boundary Test Cases

| ID | Mô tả | Input data | Expected result | Loại |
|----|-------|------------|-----------------|------|
| B01 | fullName dài đúng 2 ký tự (giới hạn dưới) | `{"fullName":"An","phone":"0912345678","email":"boundary1@gmail.com","citizenId":"334455667788"}` | 201 Created | Boundary |
| B02 | fullName dài 1 ký tự (dưới giới hạn) | `{"fullName":"A","phone":"0912345678","email":"boundary2@gmail.com","citizenId":"445566778899"}` | 400 Bad Request. Message: "Họ tên phải có ít nhất 2 ký tự" | Boundary |
| B03 | fullName dài đúng 100 ký tự (giới hạn trên) | `{"fullName":"Nguyễn Thị A B C D E F G H I J K L M N O P Q R S T U V X Y Z Một Hai Ba Bốn Năm Sáu Bảy Tám Chín Mười","phone":"0912345678","email":"boundary3@gmail.com","citizenId":"556677889900"}` | 201 Created | Boundary |
| B04 | fullName dài 101 ký tự (vượt giới hạn) | `{"fullName":"Nguyễn Thị A B C D E F G H I J K L M N O P Q R S T U V X Y Z Một Hai Ba Bốn Năm Sáu Bảy Tám Chín Mườii","phone":"0912345678","email":"boundary4@gmail.com","citizenId":"667788990011"}` | 400 Bad Request. Message: "Họ tên không được vượt quá 100 ký tự" | Boundary |
| B05 | email dài 255 ký tự (giới hạn trên) | `{"fullName":"Nguyễn Văn A","phone":"0912345678","email":"aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa@gmail.com","citizenId":"778899001122"}` | 201 Created | Boundary |
| B06 | email dài 256 ký tự (vượt giới hạn) | `{"fullName":"Nguyễn Văn A","phone":"0912345678","email":"aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa@gmail.com","citizenId":"889900112233"}` | 400 Bad Request. Message: "Email không được vượt quá 255 ký tự" | Boundary |
| B07 | citizenId toàn số 0 | `{"fullName":"Nguyễn Văn A","phone":"0912345678","email":"boundary7@gmail.com","citizenId":"000000000000"}` | 201 Created (hệ thống chấp nhận, validation thực tế tùy business rule) | Boundary |
| B08 | citizenId bắt đầu bằng 9 số 0 | `{"fullName":"Nguyễn Văn A","phone":"0912345678","email":"boundary8@gmail.com","citizenId":"000000000123"}` | 201 Created | Boundary |
| B09 | fullName có khoảng trắng ở đầu và cuối | `{"fullName":"  Nguyễn Văn A  ","phone":"0912345678","email":"boundary9@gmail.com","citizenId":"990011223344"}` | 201 Created (đã trim). Body trả về "Nguyễn Văn A" | Boundary |
| B10 | Email có subdomain dài | `{"fullName":"Nguyễn Văn A","phone":"0912345678","email":"test@mail.subdomain.corporate.company.vn","citizenId":"001122334455"}` | 201 Created | Boundary |
