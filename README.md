# 🏆 SportShop - Website Bán Đồ Thể Thao
## Spring Boot + Thymeleaf + MySQL + Bootstrap 5

---

## ⚙️ YÊU CẦU HỆ THỐNG
- Java 17+
- Maven 3.6+
- MySQL 8.0+
- IntelliJ IDEA hoặc Eclipse

---

## 🚀 HƯỚNG DẪN CHẠY PROJECT

### Bước 1: Tạo database MySQL
Mở MySQL Workbench hoặc cmd, chạy lệnh:
```sql
CREATE DATABASE sportshop;
```

### Bước 2: Import dữ liệu mẫu
```sql
SOURCE đường/dẫn/tới/sportshop_data.sql;
```
Hoặc mở file `sportshop_data.sql` trong MySQL Workbench và chạy.

### Bước 3: Cấu hình kết nối database
Mở file `src/main/resources/application.properties`:
```properties
spring.datasource.username=root         # Tên user MySQL của bạn
spring.datasource.password=123456       # Password MySQL của bạn
```

### Bước 4: Chạy project
Trong IntelliJ: Nhấn nút **Run** trên class `SportShopApplication.java`

Hoặc dùng Maven:
```bash
mvn spring-boot:run
```

### Bước 5: Mở trình duyệt
Truy cập: http://localhost:8080

---

## 👤 TÀI KHOẢN MẶC ĐỊNH

| Vai trò | Email | Mật khẩu |
|---------|-------|----------|
| Admin | admin@sportshop.vn | admin123 |
| User | user@sportshop.vn | user123 |

---

## 📋 TÍNH NĂNG

### Người dùng (User)
- ✅ Đăng ký / Đăng nhập
- ✅ Xem danh sách sản phẩm
- ✅ Lọc theo danh mục
- ✅ Tìm kiếm sản phẩm
- ✅ Xem chi tiết sản phẩm
- ✅ Thêm vào giỏ hàng
- ✅ Cập nhật / Xóa sản phẩm trong giỏ
- ✅ Đặt hàng
- ✅ Xem lịch sử đơn hàng

### Quản trị (Admin) - /admin
- ✅ Dashboard tổng quan
- ✅ Quản lý sản phẩm (thêm/sửa/xóa + upload ảnh)
- ✅ Quản lý danh mục
- ✅ Quản lý đơn hàng + cập nhật trạng thái

---

## 🗂️ CẤU TRÚC PROJECT
```
sportshop/
├── pom.xml
├── sportshop_data.sql          ← File SQL dữ liệu mẫu
└── src/main/
    ├── java/com/sportshop/
    │   ├── controller/         ← Xử lý request
    │   ├── service/            ← Business logic
    │   ├── repository/         ← JPA repositories
    │   ├── model/              ← Entity classes
    │   ├── dto/                ← CartItem DTO
    │   └── config/             ← Spring Security
    └── resources/
        ├── templates/
        │   ├── user/           ← Giao diện người dùng
        │   ├── admin/          ← Giao diện quản trị
        │   └── fragments/      ← Layout chung
        ├── static/
        │   ├── css/
        │   ├── js/
        │   └── images/
        └── application.properties
```
