package com.api.service;

import com.api.dto.response.NewsResponse;
import java.util.List;

/** Truy vấn tin tức bất động sản (chỉ đọc). */
public interface NewsService {

    /**
     * Lấy danh sách tin tức mới nhất theo ngày tạo.
     *
     * @param limit số lượng tin cần lấy (mặc định 4, tối đa 20)
     * @return danh sách {@link NewsResponse} mới nhất
     */
    List<NewsResponse> findLatest(int limit);
}
