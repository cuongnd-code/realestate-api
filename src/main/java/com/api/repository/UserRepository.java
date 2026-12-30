package com.api.repository;

import com.api.entity.User;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/** Truy vấn bảng users bằng Spring Data JPA (các nghiệp vụ phức tạp sau này dùng Procedure/Query riêng). */
public interface UserRepository extends JpaRepository<User, Long> {

    /**
     * Tìm tài khoản chưa bị xóa mềm theo địa chỉ email.
     *
     * @param email địa chỉ email đã chuẩn hóa chữ thường
     * @return {@link Optional} chứa {@link User} nếu tìm thấy, hoặc rỗng nếu không tồn tại
     */
    Optional<User> findByEmailAndDeletedFalse(String email);

    /**
     * Tìm tài khoản chưa bị xóa mềm theo số điện thoại.
     *
     * @param phone số điện thoại đăng nhập của người dùng
     * @return {@link Optional} chứa {@link User} nếu tìm thấy, hoặc rỗng nếu không tồn tại
     */
    Optional<User> findByPhoneAndDeletedFalse(String phone);

    /**
     * Đánh dấu tài khoản đã xác thực email thành công.
     *
     * @param userId mã định danh của tài khoản cần kích hoạt
     * @return số bản ghi được cập nhật
     */
    @Modifying
    @Query("UPDATE User user SET user.emailVerified = true, user.updatedAt = CURRENT_TIMESTAMP WHERE user.id = :userId")
    int markEmailVerified(@Param("userId") Long userId);
}
