# BookStore Web MVP

## 1. Giới thiệu

BookStore là website bán sách trực tuyến được xây dựng trong học phần Phát triển phần mềm hướng đối tượng.

Hệ thống áp dụng kiến trúc phân tầng (Layered Architecture) kết hợp mô hình MVC, tập trung vào việc tái sử dụng và mở rộng SalesPoint Framework để quản lý sách, tài khoản, tồn kho, giỏ hàng và đơn hàng.

## 2. Chức năng hệ thống

Hệ thống phục vụ ba nhóm người dùng:

- Guest: Khách truy cập chưa đăng nhập.
- CUSTOMER: Khách hàng.
- ADMIN: Quản trị viên.

| Mã | Chức năng | Đối tượng |
|---|---|---|
| FR01 | Xem trang chủ | Guest |
| FR02 | Xem danh mục sách | Guest |
| FR03 | Tìm kiếm sách theo tên, ISBN hoặc tác giả | Guest |
| FR04 | Xem chi tiết sách | Guest |
| FR05 | Đăng ký tài khoản | Guest |
| FR06 | Đăng nhập | Người dùng |
| FR07 | Đăng xuất | Người dùng |
| FR08 | Xem giỏ hàng | CUSTOMER |
| FR09 | Thêm sách vào giỏ hàng | CUSTOMER |
| FR10 | Cập nhật số lượng sách trong giỏ hàng | CUSTOMER |
| FR11 | Xóa sách khỏi giỏ hàng | CUSTOMER |
| FR12 | Đặt hàng và thanh toán mô phỏng | CUSTOMER |
| FR13 | Xem lịch sử mua hàng cá nhân | CUSTOMER |
| FR14 | Xem danh sách sách và tồn kho | ADMIN |
| FR15 | Thêm sách mới | ADMIN |
| FR16 | Cập nhật thông tin sách | ADMIN |
| FR17 | Nhập thêm số lượng tồn kho | ADMIN |

Các chức năng công khai cũng có thể được truy cập bởi người dùng đã đăng nhập.

## 3. Công nghệ sử dụng

| Thành phần | Công nghệ |
|---|---|
| Programming Language | Java 21 |
| Application Framework | Spring Boot 3.3.4 |
| Domain Framework | SalesPoint 10.0.0 |
| Web Framework | Spring MVC |
| Frontend | Thymeleaf, HTML, CSS |
| Security | Spring Security |
| Persistence | Spring Data JPA, Hibernate |
| Database | H2 Database |
| Build Tool | Maven |
| Testing | JUnit 5, Spring Boot Test, AssertJ |

## 4. Kiến trúc hệ thống

Hệ thống được triển khai dưới dạng Monolithic Architecture, sử dụng Layered Architecture kết hợp mô hình MVC.

- Presentation Layer: Tiếp nhận yêu cầu HTTP và hiển thị giao diện thông qua Controller và Thymeleaf.
- Business Layer: Xử lý nghiệp vụ, kiểm tra dữ liệu và điều phối các hoạt động của hệ thống.
- Data Access Layer: Truy xuất dữ liệu thông qua Repository và các API của SalesPoint.
- Persistence Layer: Quản lý lưu trữ dữ liệu thông qua Spring Data JPA và Hibernate.
- Database: Sử dụng H2 Database để lưu trữ dữ liệu lâu dài.

Spring Security đảm nhiệm xác thực và phân quyền người dùng.

Giỏ hàng được quản lý thông qua HTTP Session. Khi khách hàng đặt hàng, dữ liệu giỏ hàng được chuyển thành đơn hàng và lưu trữ trong cơ sở dữ liệu.

## 5. Cấu trúc mã nguồn

```text
BookStore/
├── src/
│   ├── main/
│   │   ├── java/com/example/bookstore/
│   │   │   ├── config/
│   │   │   ├── controller/
│   │   │   ├── dto/
│   │   │   ├── exception/
│   │   │   ├── model/
│   │   │   ├── repository/
│   │   │   ├── service/
│   │   │   └── BookStoreApplication.java
│   │   └── resources/
│   │       ├── static/
│   │       ├── templates/
│   │       └── application.properties
│   └── test/
│       └── java/com/example/bookstore/
│           └── BookStoreIntegrationTest.java
├── .gitignore
├── pom.xml
└── README.md
```

### Trách nhiệm của các package

| Package | Trách nhiệm |
|---|---|
| config | Cấu hình bảo mật và khởi tạo dữ liệu mẫu |
| controller | Tiếp nhận HTTP request và điều phối xử lý |
| dto | Truyền dữ liệu giữa nghiệp vụ và giao diện |
| exception | Xử lý ngoại lệ của hệ thống |
| model | Biểu diễn các đối tượng miền nghiệp vụ |
| repository | Định nghĩa các thao tác truy xuất dữ liệu |
| service | Xử lý logic nghiệp vụ |

## 6. Tái sử dụng và mở rộng SalesPoint Framework

Hệ thống tái sử dụng trực tiếp 14 kiểu thành phần của SalesPoint Framework, không tính annotation `@EnableSalespoint`.

| STT | Thành phần | Mục đích sử dụng |
|---|---|---|
| 1 | Product | Xây dựng lớp Book |
| 2 | Catalog | Xây dựng interface BookCatalog |
| 3 | Order | Xây dựng lớp BookOrder |
| 4 | OrderManagement | Quản lý vòng đời đơn hàng |
| 5 | UniqueInventory | Quản lý tồn kho |
| 6 | UniqueInventoryItem | Biểu diễn tồn kho của từng sản phẩm |
| 7 | Quantity | Biểu diễn số lượng |
| 8 | UserAccount | Biểu diễn tài khoản người dùng |
| 9 | UserAccountManagement | Quản lý tài khoản |
| 10 | UserAccountIdentifier | Định danh tài khoản |
| 11 | UnencryptedPassword | Tiếp nhận mật khẩu khi tạo tài khoản |
| 12 | Role | Phân quyền người dùng |
| 13 | Cart | Xử lý các mục giỏ hàng khi đặt hàng |
| 14 | Cash | Mô phỏng phương thức thanh toán |

### 6.1. White-box Reuse

Mở rộng các thành phần của SalesPoint thông qua cơ chế kế thừa:

- `Book extends Product`: Bổ sung ISBN, tác giả và mô tả sách.
- `BookOrder extends Order`: Điều chỉnh cơ chế tính tổng tiền phù hợp với đơn vị tiền tệ VND.
- `BookCatalog extends Catalog<Book>`: Bổ sung các phương thức truy vấn sách.

### 6.2. Black-box Reuse

Sử dụng các API và thành phần có sẵn của SalesPoint để thực hiện:

- Quản lý tài khoản và phân quyền.
- Quản lý số lượng tồn kho.
- Xử lý giỏ hàng.
- Tạo và lưu trữ đơn hàng.
- Thanh toán mô phỏng.
- Hoàn tất đơn hàng và cập nhật tồn kho.

Hệ thống không thay đổi mã nguồn lõi của SalesPoint Framework.

### 6.3. Xử lý đơn hàng

Giỏ hàng được quản lý bởi `CartService` thông qua HTTP Session.

Khi khách hàng đặt hàng, `OrderService` tạo đối tượng `Cart` của SalesPoint, chuyển các mục giỏ hàng vào `BookOrder`, sau đó sử dụng `OrderManagement` để lưu, thanh toán mô phỏng và hoàn tất đơn hàng.

SalesPoint đảm nhiệm việc cập nhật tồn kho khi đơn hàng được hoàn tất.

Lớp `BookOrder` ghi đè phương thức `getTotal()` nhằm đảm bảo các phép tính tiền tệ sử dụng thống nhất đơn vị VND, tránh lỗi không tương thích tiền tệ VND/EUR.

## 7. Hướng dẫn cài đặt và chạy

### 7.1. Yêu cầu môi trường

- JDK 21.
- Apache Maven.
- Spring Tool Suite (STS) hoặc IDE hỗ trợ Java và Spring Boot.
- Kết nối Internet để tải các dependency trong lần chạy đầu tiên.

### 7.2. Clone repository

```bash
git clone https://github.com/quannguyen240505-ai/BookStore.git
cd BookStore
```

### 7.3. Chạy bằng Maven

```bash
mvn clean test
mvn spring-boot:run
```

### 7.4. Chạy bằng Spring Tool Suite

1. Mở Spring Tool Suite.
2. Chọn File > Import.
3. Chọn Maven > Existing Maven Projects.
4. Chọn thư mục chứa file pom.xml.
5. Thực hiện Maven > Update Project.
6. Mở file BookStoreApplication.java.
7. Chọn Run As > Spring Boot App.

### 7.5. Truy cập hệ thống

Sau khi ứng dụng khởi động thành công, truy cập:

http://localhost:8080

Hệ thống sử dụng H2 Database và tự động khởi tạo cơ sở dữ liệu. Không cần cài đặt MySQL hoặc tạo database thủ công.

Lớp `DemoData` chịu trách nhiệm khởi tạo tài khoản và dữ liệu sách mẫu.

## 8. Tài khoản demo

| Vai trò | Username | Password |
|---|---|---|
| ADMIN | admin | AdminDemo123! |
| CUSTOMER | customer | BookDemo123! |

Các tài khoản trên chỉ phục vụ mục đích học tập và kiểm thử trong môi trường local.

Khách truy cập có thể xem danh mục, tìm kiếm và xem chi tiết sách mà không cần đăng nhập.

## 9. Kiểm thử hệ thống

Hệ thống cung cấp 5 test tích hợp trong lớp `BookStoreIntegrationTest.java`.

| STT | Test Method | Nội dung kiểm thử |
|---|---|---|
| 1 | orderUsesVndAndUpdatesInventory | Đặt hàng, tính tổng tiền VND và cập nhật tồn kho |
| 2 | rejectsInsufficientStock | Từ chối đặt hàng vượt quá tồn kho |
| 3 | rejectsDuplicateIsbn | Từ chối thêm sách có ISBN trùng |
| 4 | rejectsEmptyCart | Từ chối đặt hàng khi giỏ hàng rỗng |
| 5 | registrationAndOrderOwnership | Đăng ký tài khoản và kiểm tra lịch sử đơn hàng của tài khoản mới |

Các test sử dụng H2 in-memory để tách biệt dữ liệu kiểm thử với dữ liệu của ứng dụng.

Chạy kiểm thử:

```bash
mvn clean test
```

Hoặc chọn Run As > JUnit Test trong Spring Tool Suite.

## 10. Phạm vi và giới hạn

BookStore được xây dựng dưới dạng Minimum Viable Product (MVP), tập trung vào các nghiệp vụ cốt lõi của website bán sách trực tuyến.

Các chức năng chưa nằm trong phạm vi MVP:

- Tích hợp cổng thanh toán trực tuyến thực tế.
- Quản lý giao hàng và vận chuyển.
- Quản lý nhiều cửa hàng hoặc nhiều kho.
- Quản lý đơn hàng dành cho ADMIN.
- Thống kê và báo cáo doanh thu.

## 11. Tài liệu tham khảo

- [SalesPoint Framework 10.0.0](https://github.com/st-tu-dresden/salespoint/tree/10.0.0)
- [SalesPoint Reference Documentation](https://st.inf.tu-dresden.de/SalesPoint/salespoint-reference.html)
- [Spring Boot Documentation](https://docs.spring.io/spring-boot/3.3/)
- [UI UX Pro Max](https://github.com/nextlevelbuilder/ui-ux-pro-max-skill)
