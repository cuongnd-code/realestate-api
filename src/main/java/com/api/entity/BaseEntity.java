package com.api.entity;

import java.time.Instant;

/** Lớp cha chứa các cột chung (POJO thuần, được map từ kết quả hàm DB). */
public abstract class BaseEntity {
    private Long id;
    private Instant createdAt;
    private Instant updatedAt;
    /** Xóa mềm: true = đã xóa, dữ liệu vẫn còn trong DB. */
    private boolean deleted;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }
    public boolean isDeleted() { return deleted; }
    public void setDeleted(boolean deleted) { this.deleted = deleted; }
}
