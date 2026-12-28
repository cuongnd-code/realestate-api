package com.api.repository;

import com.api.entity.User;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

/** Truy vấn bảng users bằng Spring Data JPA (các nghiệp vụ phức tạp sau này dùng Procedure/Query riêng). */
public interface UserRepository extends JpaRepository<User, Long> {

    /** Tìm tài khoản chưa bị xóa mềm theo email. */
    Optional<User> findByEmailAndDeletedFalse(String email);

    /** Tìm tài khoản chưa bị xóa mềm theo số điện thoại. */
    Optional<User> findByPhoneAndDeletedFalse(String phone);
}
