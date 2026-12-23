package com.api.service;

import com.api.dto.response.PageResponse;
import com.api.dto.response.ProjectResponse;
import java.util.List;

/** Truy vấn danh sách dự án bất động sản (chỉ đọc). */
public interface ProjectService {

    /**
     * Tìm kiếm và phân trang danh sách dự án, sắp xếp theo ngày tạo mới nhất.
     *
     * @param name        từ khóa tên dự án (tùy chọn, tìm gần đúng không phân biệt hoa thường)
     * @param developer   từ khóa chủ đầu tư (tùy chọn, tìm gần đúng)
     * @param area        từ khóa khu vực (tùy chọn, tìm gần đúng)
     * @param projectType mã loại hình dự án (tùy chọn, vd: {@code APARTMENT}, {@code VILLA}, {@code TOWNHOUSE})
     * @param statusCode  mã trạng thái dự án (tùy chọn, vd: {@code COMING_SOON}, {@code OPEN_FOR_SALE}, {@code SOLD_OUT})
     * @param page        chỉ số trang bắt đầu từ 0
     * @param size        số dự án mỗi trang (mặc định 12, tối đa 50)
     * @return {@link PageResponse} chứa danh sách {@link ProjectResponse} và thông tin phân trang
     */
    PageResponse<ProjectResponse> search(
            String name, String developer, String area,
            String projectType, String statusCode, int page, int size);

    /**
     * Lấy toàn bộ danh sách dự án HOT, sắp xếp theo ngày tạo mới nhất.
     *
     * @return danh sách {@link ProjectResponse} có {@code hot = true}
     */
    List<ProjectResponse> findAllHot();
}
