# realestate-api

Backend API chức năng **Đăng nhập** (Spring Boot 3.3.5, Java 17, PostgreSQL 17, Swagger/OpenAPI).

## 1. Chạy dự án (Local)

```powershell
# 1. Khởi động PostgreSQL (cổng 5433)
docker compose up -d

# 2. Chạy ứng dụng
mvn spring-boot:run
```

- **Base URL:** `http://localhost:8080`
- **Swagger UI:** `http://localhost:8080/swagger-ui.html`
- **Đa ngôn ngữ (i18n):** mặc định tiếng Việt; gửi header `Accept-Language: en` để nhận thông báo tiếng Anh.
- **Tài khoản test mẫu** (mật khẩu chung: `123456`):
  - Đã xác thực: `admin@realestate.com` / `0900000000`
  - Chưa xác thực OTP: `admin2@realestate.com` / `0900000002`

---

## 2. API Đăng nhập

### `POST /api/auth/login`
- **Header:** `Content-Type: application/json`
- **Body:**
```json
{
  "identifier": "admin@realestate.com",
  "password": "123456",
  "rememberMe": true
}
```
- **Các trạng thái trả về:**
  - `200 OK`: đăng nhập thành công, trả về JWT (`rememberMe = true` sống 30 ngày, `false` sống 1 giờ).
  - `401 Unauthorized` (`BAD_CREDENTIALS`): sai tài khoản hoặc mật khẩu.
  - `403 Forbidden` (`ACCOUNT_NOT_VERIFIED`): tài khoản chưa xác thực OTP qua email (trả kèm `errors.email` để frontend điều hướng sang màn hình lấy lại OTP).
