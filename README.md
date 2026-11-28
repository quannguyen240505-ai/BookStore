# BookStore Web MVP

Ứng dụng website bán sách học tập, sử dụng Java 21, Spring Boot 3.3.4, SalesPoint 10.0.0, Thymeleaf, H2 và Maven. Không phải POS bán tại quầy.

## Phạm vi MVP

| Mã | Chức năng | Quyền |
|---|---|---|
| FR01 | Danh mục và tìm kiếm theo tên, ISBN, tác giả | Công khai |
| FR02 | Xem chi tiết sách | Công khai |
| FR03 | Đăng ký, đăng nhập, đăng xuất | Người dùng |
| FR04 | Thêm, cập nhật, bỏ sách trong giỏ | CUSTOMER |
| FR05 | Đặt hàng và thanh toán mô phỏng | CUSTOMER |
| FR06 | Lịch sử mua hàng của mình | CUSTOMER |
| FR07 | Thêm/sửa sách, xem và nhập tồn kho | ADMIN |

Trang chủ công khai dẫn đến danh mục. Không có dashboard, thống kê doanh thu, quản lý đơn hàng ADMIN, vận chuyển hoặc thanh toán thật. Bìa sách là hình minh họa CSS.

## Thiết lập môi trường

1. Cài JDK 21 và Spring Tools for Eclipse (STS), có Maven (STS tích hợp Maven).
2. Dừng ứng dụng cũ để giải phóng cổng 8080. Giải nén project vào thư mục mới.
3. STS: File > Import > Maven > Existing Maven Projects. Chọn thư mục chứa `pom.xml`.
4. Maven > Update Project, rồi Run As > Spring Boot App với `BookStoreApplication.java`.
5. Mở http://localhost:8080. Không cần đăng nhập để xem sách.

Tài khoản demo (chỉ dùng localhost):

- ADMIN: `admin` / `AdminDemo123!`; quản trị tại `/admin/books`.
- CUSTOMER: `customer` / `BookDemo123!`; mua sách và xem đơn cá nhân.

H2 tự tạo database `data/bookstore-mvp.mv.db` theo working directory. Không cần MySQL; user `sa`, mật khẩu rỗng dùng cho phát triển local. Dữ liệu POS và v2 cũ không được di chuyển. Không ghi đè source cũ để tránh tồn tại class/controller trùng.

## Kiến trúc

Layered Architecture kết hợp Spring MVC; các package phân theo tầng kỹ thuật:

- `controller`: nhận HTTP request, gọi service, trả về Thymeleaf view.
- `service`: kiểm tra nghiệp vụ, quản lý giỏ session và transaction, gọi SalesPoint.
- `repository`: `BookCatalog` mở rộng `Catalog<Book>`.
- `model`: `Book extends Product`, `BookOrder extends Order`.
- `dto`: form và dữ liệu dành cho giao diện; không render entity JPA trực tiếp.
- `config`: Spring Security, khởi tạo dữ liệu demo.
- `exception`: xử lý đầu vào không hợp lệ.

Giỏ hàng giữ ISBN/số lượng trong session. Khi đặt hàng, `OrderService` tạo `Cart` SalesPoint từ dữ liệu này và dùng `addItemsTo(BookOrder)`. `OrderManagement` lưu, thanh toán mô phỏng và hoàn tất đơn; `UniqueInventory` xử lý giảm tồn kho. `BookOrder.getTotal()` cộng tiền hàng và phụ phí với số 0 VND nhằm tránh lỗi `Currency mismatch: VND/EUR` của SalesPoint 10.0.0 khi danh sách phụ phí trống. Không sửa mã lõi SalesPoint.

## Kiểm thử

Chạy `mvn clean test` hoặc Run As > JUnit Test trong STS. Các test dùng H2 in-memory riêng. Chưa chạy build/test trong môi trường tạo ZIP vì không có Maven và không phân giải được kho dependency. Đừng coi các test đã PASS trước khi chạy thực tế.

Luồng demo: mở trang chủ khi chưa đăng nhập; tìm kiếm và xem chi tiết; đăng ký; đăng nhập CUSTOMER; thêm 2 đầu sách; cập nhật giỏ; đặt hàng; xem đơn cá nhân; đăng xuất; đăng nhập ADMIN; thêm/sửa sách và nhập kho; đối chiếu tồn kho sau giao dịch. Kiểm thử thêm việc CUSTOMER không vào được `/admin/books`, ADMIN không mua hàng, không đặt vượt tồn và không thêm ISBN trùng. Chụp ảnh từ ứng dụng thực tế sau khi chạy thành công.

## Tham khảo

- https://st.inf.tu-dresden.de/SalesPoint/salespoint-reference.html
- https://github.com/st-tu-dresden/salespoint/tree/10.0.0
- https://github.com/nextlevelbuilder/ui-ux-pro-max-skill (tham khảo thủ công nguyên tắc giao diện)
