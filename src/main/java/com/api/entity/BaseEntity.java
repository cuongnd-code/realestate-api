package com.api.entity;

import java.time.Instant;
import lombok.Getter;
import lombok.experimental.SuperBuilder;

/** Lớp cha chứa các cột chung (bất biến, khởi tạo qua Builder, không mở setter công khai). */
@Getter
@SuperBuilder
public abstract class BaseEntity {
    private final Long id;
    private final Instant createdAt;
    private final Instant updatedAt;
    /** Xóa mềm: true = đã xóa, dữ liệu vẫn còn trong DB. */
    private final boolean deleted;
}
