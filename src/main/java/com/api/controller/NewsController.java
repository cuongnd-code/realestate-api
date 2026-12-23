package com.api.controller;

import com.api.config.Messages;
import com.api.dto.response.ApiResponse;
import com.api.dto.response.NewsResponse;
import com.api.service.NewsService;
import java.util.List;
import org.springframework.web.bind.annotation.*;

/** API công khai cho khối Tin tức. */
@RestController
@RequestMapping("/api/news")
public class NewsController {
    private final NewsService newsService;
    private final Messages messages;

    public NewsController(NewsService newsService, Messages messages) {
        this.newsService = newsService;
        this.messages = messages;
    }

    /**
     * Lấy danh sách tin tức mới nhất theo ngày tạo.
     *
     * @param limit số lượng tin cần lấy (mặc định 4)
     * @return {@link ApiResponse} chứa danh sách {@link NewsResponse} mới nhất
     */
    @GetMapping("/latest")
    public ApiResponse<List<NewsResponse>> latest(@RequestParam(defaultValue = "4") int limit) {
        return ApiResponse.ok(newsService.findLatest(limit), messages.get("success.news.latest"));
    }
}
