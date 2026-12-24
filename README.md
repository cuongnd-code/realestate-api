# realestate-api

Backend API chức năng **Đăng nhập & Xác thực OTP** (Spring Boot 3.3.5, Java 17, PostgreSQL 17, Redis 7).

## 1. Chạy dự án (Local)

```powershell
# 1. Khởi động PostgreSQL (cổng 5433) + Redis (cổng 6379)
docker compose up -d

# 2. Chạy ứng dụng (profile dev mặc định đọc từ application-dev.properties)
mvn spring-boot:run
```

- **Base URL:** `http://localhost:8080`
- **Đa ngôn ngữ (i18n):** mặc định tiếng Việt; gửi header `Accept-Language: en` để nhận thông báo tiếng Anh.
- **Tài khoản test mẫu** (mật khẩu chung: `123456`):
  - Đã xác thực: `admin@realestate.com` / `0900000000`
  - Chưa xác thực OTP: `admin2@realestate.com` / `0900000002`

---

## 2. Danh sách API để test (`/api/auth`)

### 1. Đăng nhập (Email hoặc SĐT)
- **Endpoint:** `POST /api/auth/login`
- **Header:** `Content-Type: application/json`
- **Body:**
```json
{
  "identifier": "admin@realestate.com",
  "password": "123456",
  "rememberMe": true
}
```
- **Ghi chú:**
  - `identifier`: nhập email hoặc số điện thoại (`0900000000`).
  - `rememberMe`: `true` → JWT sống 30 ngày; `false` → JWT sống 1 giờ.
  - Nếu tài khoản chưa xác thực email → trả `403` (`code: "ACCOUNT_NOT_VERIFIED"`), đồng thời tự sinh OTP 6 số (lưu Redis TTL 5 phút) và gửi qua email.

### 2. Xác thực OTP
- **Endpoint:** `POST /api/auth/verify-otp`
- **Header:** `Content-Type: application/json`
- **Body:**
```json
{
  "email": "admin2@realestate.com",
  "otp": "123456"
}
```
- **Kết quả:** `200 OK`, trả về `accessToken` (JWT) và kích hoạt tài khoản (`email_verified = true`).

### 3. Gửi lại OTP
- **Endpoint:** `POST /api/auth/resend-otp`
- **Header:** `Content-Type: application/json`
- **Body:**
```json
{
  "email": "admin2@realestate.com"
}
```
