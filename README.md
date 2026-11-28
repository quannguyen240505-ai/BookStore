# BookStore MVP — SalesPoint 10.0.0

Bản thực hành môn Phát triển phần mềm hướng đối tượng. Phạm vi: một cửa hàng, một kho, một nhân viên thu ngân. Mỗi lần bán chọn một đầu sách và số lượng; chưa có giỏ nhiều đầu sách, thanh toán online, quản lý đa kho hoặc báo cáo kế toán đầy đủ.

## Chạy bằng Spring Tool Suite / Eclipse

1. Cài JDK 21 và Maven 3.9.x (hoặc Maven tích hợp trong IDE).
2. Giải nén ZIP. Chọn File → Import → Maven → Existing Maven Projects → thư mục chứa pom.xml.
3. Maven → Update Project để tải dependency từ Maven Central và repository SalesPoint.
4. Mở BookStoreApplication.java → Run As → Spring Boot App (hoặc Java Application).
5. Truy cập http://localhost:8080. Tài khoản demo: `cashier` / `BookDemo123!`.

Chạy bằng PowerShell tại thư mục project nếu đã cài Maven:

```powershell
java -version
mvn -version
mvn clean test
mvn spring-boot:run
```

H2 lưu dữ liệu trong thư mục `data`. Để reset dữ liệu demo, tắt ứng dụng rồi xóa thư mục `data` (chỉ khi không cần dữ liệu đã nhập).

## Tính năng và luồng demo

- Đăng nhập bằng tài khoản SalesPoint; giao diện danh mục có sẵn 3 sách mẫu.
- Tìm `Fowler` hoặc ISBN `9780134757599`.
- Thêm sách bằng tên, ISBN, tác giả, giá VND, tồn kho ban đầu. ISBN được kiểm tra dạng 10/13 ký tự và không trùng; chưa kiểm tra checksum.
- Nhập thêm 2 quyển, quan sát tồn kho tăng.
- Chọn bán 1 hoặc nhiều quyển của cùng một đầu sách; tồn kho phải giảm tương ứng sau khi OrderManagement hoàn tất đơn.
- Xem lịch sử đơn và tổng giá trị các đơn hoàn tất.
- Nhập số lượng bán vượt tồn: service phải từ chối. Nhập ISBN trùng: service phải từ chối.

## Dùng lại và mở rộng

| SalesPoint | BookStore |
|---|---|
| Product | Book extends Product; thêm isbn và author |
| Catalog | BookCatalog extends Catalog<Book>; thêm truy vấn ISBN/tác giả/tên |
| UniqueInventory, Quantity | BookService tạo bản ghi tồn, nhập thêm, xem lượng tồn |
| UserAccountManagement | Tạo và tra cứu tài khoản thu ngân mẫu |
| Order, OrderManagement, Cash | BookSaleService tạo đơn, save, payOrder, completeOrder |
| OrderCompleted event | SalesPoint tự cập nhật tồn kho; ứng dụng không trừ kho lần hai |

## Kiểm thử và giới hạn xác minh

Đã cung cấp 3 test tích hợp JUnit: luồng thêm/tìm/nhập/bán và lịch sử; thiếu tồn kho/số lượng không hợp lệ; trùng ISBN. **Chưa chạy Maven build hoặc test** trong môi trường tạo ZIP vì thiếu Maven và mạng tải dependency. Spring Boot 3.3.4 được chọn để ghép với SalesPoint 10.0.0, nhưng tương thích runtime chưa được kiểm chứng. Nếu IDE báo lỗi dependency/API hoặc cấu hình Spring Security, hãy dùng log để điều chỉnh trước khi demo. Đây là mã nguồn MVP dự thảo, không phải sản phẩm đã nghiệm thu. Cấu hình chỉ bind localhost, tài khoản mật khẩu demo; không triển khai ra Internet. Chưa xử lý đầy đủ giao dịch đồng thời nhiều thu ngân, hoàn tiền, hủy đơn hoặc kiểm tra checksum ISBN.

## Tài liệu

- SalesPoint Technical Reference v10: https://st.inf.tu-dresden.de/SalesPoint/v10.0/salespoint-reference.html
- SalesPoint API: https://st.inf.tu-dresden.de/SalesPoint/api/
- VideoShop mẫu: https://github.com/st-tu-dresden/videoshop
