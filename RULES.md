# Quy tắc code – realestate-api

1. Phân tầng một chiều: Controller → Service → Repository. Controller không chứa logic, không gọi Repository.
2. Không trả Entity ra API; luôn dùng DTO (`dto/request`, `dto/response`). Chuyển đổi qua `mapper/`.
3. Mọi response (kể cả lỗi) dùng `ApiResponse<T>`, có `code` ổn định cho frontend.
4. Validate đầu vào bằng `@Valid` ở request DTO; nghiệp vụ kiểm tra trong service.
5. Không nuốt exception; ném `BusinessException(ErrorCode)`, `GlobalExceptionHandler` xử lý.
6. Không hardcode message: mọi chuỗi hiển thị nằm trong `messages*.properties` (vi, en). Thêm lỗi mới = 1 dòng `ErrorCode` + key ở cả 2 file.
7. Không hardcode secret/URL DB/JWT key; dùng biến môi trường (`DB_URL`, `DB_USER`, `DB_PASSWORD`, `JWT_SECRET`).
8. Mật khẩu và OTP chỉ lưu BCrypt, không log mật khẩu/token/OTP (trừ `LogEmailService` ở profile dev).
9. Truy cập DB: Repository chỉ gọi Stored Procedure (`CALL sp_xxx(...)`) cho thao tác ghi và Function (`SELECT * FROM fn_xxx(...)`) cho thao tác đọc, không viết SQL thô trong Java. Script nằm trong `src/main/resources/db/schema.sql`.
10. `@Transactional` đặt ở service; chú ý `noRollbackFor` khi cần lưu dữ liệu trước khi ném lỗi.
11. URL danh từ số nhiều (`/api/projects`); class có hậu tố rõ (`XxxService`, `XxxRequest`); dùng enum thay chuỗi cứng.
12. Entity extends `BaseEntity`; xóa mềm bằng `deleted`.
13. API danh sách luôn phân trang.
14. Git: mỗi chức năng một branch, commit nhỏ, không commit trực tiếp lên `main`.
15. Mỗi service có ít nhất một unit test.
16. File `.properties`/`.sql` có tiếng Việt phải lưu UTF-8; sửa bằng IDE, không dùng PowerShell `Set-Content`.
17. Mọi `interface` và hàm `public` ở Controller/Service đều có Javadoc ngắn gọn mô tả rõ mục đích.
18. Entity dùng `@Getter` + `@SuperBuilder` (Lombok) với field `final`, không mở `@Setter` công khai tràn lan.
