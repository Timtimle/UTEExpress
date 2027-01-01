# UTEExpress

Website quản lý chuỗi giao nhận: khách tạo vận đơn, bưu cục điều phối, xe trung chuyển, shipper giao hàng và thu hộ tiền, quản trị viên theo dõi toàn hệ thống.

![Trang chủ](docs/trang-chu.png)

**Công nghệ:** Spring Boot 3.5, JSP/JSTL, Bootstrap 5, Spring Data JPA, JWT, WebSocket. CSDL: SQL Server, MySQL, PostgreSQL hoặc H2.

## Nhóm 4 - WEPR330479

| Thành viên | MSSV | Chức năng |
|---|---|---|
| Nguyễn Gia Bảo | 24110008 | Đăng ký, OTP, đăng nhập, quên mật khẩu, tính cước, tạo và tra cứu vận đơn |
| Cao Gia Huy | 24110018 | Điều phối, lấy hàng, trung chuyển, giao hàng, hoàn hàng |
| Nguyễn Nhân Hiếu Nghĩa | 24110035 | Đối soát COD, thông báo và chat, quản trị, REST API |

GVHD: Nguyễn Hữu Trung

## Chạy thử

Cần JDK 17 trở lên và Maven 3.9. Lệnh dưới dùng H2, không cần cài CSDL:

```bash
mvn spring-boot:run "-Dspring-boot.run.profiles=h2"
```

Mở http://localhost:8080

Dùng CSDL thật: đổi `spring.profiles.active` trong `application.yml` thành `sqlserver`, `mysql` hoặc `postgres`, rồi đặt biến môi trường `DB_USERNAME` và `DB_PASSWORD`.

Gửi OTP qua Gmail: đặt biến môi trường `SPRING_MAIL_USERNAME`, `APP_MAILFROM` và `GMAIL_APP_PASSWORD` (mật khẩu ứng dụng).

## Tài khoản mẫu

Mật khẩu chung: `123456`

| Vai trò | Tên đăng nhập |
|---|---|
| Quản trị viên | `admin` |
| Quản lý bưu cục | `manager.hcm`, `manager.hn`, `manager.dn` |
| Shipper | `shipper.hcm1`, `shipper.hcm2`, `shipper.hn1`, `shipper.hn2`, `shipper.dn1` |
| Khách hàng | `khach1` đến `khach4` |
