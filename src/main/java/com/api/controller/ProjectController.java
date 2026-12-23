package com.api.controller;

import com.api.config.Messages;
import com.api.dto.response.ApiResponse;
import com.api.dto.response.PageResponse;
import com.api.dto.response.ProjectResponse;
import com.api.service.ProjectService;
import java.util.List;
import org.springframework.web.bind.annotation.*;

/** API công khai cho trang Danh sách dự án bất động sản. */
@RestController
@RequestMapping("/api/projects")
public class ProjectController {
    private final ProjectService projectService;
    private final Messages messages;

    public ProjectController(ProjectService projectService, Messages messages) {
        this.projectService = projectService;
        this.messages = messages;
    }

    /**
     * Lấy danh sách dự án có phân trang (mặc định 12 dự án/trang), sắp xếp mới nhất và lọc theo 5 tiêu chí.
     *
     * @param name        từ khóa tên dự án (tùy chọn)
     * @param developer   từ khóa chủ đầu tư (tùy chọn)
     * @param area        từ khóa khu vực (tùy chọn)
     * @param projectType mã loại hình dự án (tùy chọn)
     * @param statusCode  mã trạng thái dự án, vd {@code COMING_SOON} (tùy chọn)
     * @param page        số trang, bắt đầu từ 0 (mặc định 0)
     * @param size        số dự án mỗi trang (mặc định 12)
     * @return {@link ApiResponse} chứa {@link PageResponse} danh sách {@link ProjectResponse}
     */
    @GetMapping
    public ApiResponse<PageResponse<ProjectResponse>> search(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String developer,
            @RequestParam(required = false) String area,
            @RequestParam(required = false) String projectType,
            @RequestParam(required = false) String statusCode,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size) {
        return ApiResponse.ok(
                projectService.search(name, developer, area, projectType, statusCode, page, size),
                messages.get("success.project.list"));
    }

    /**
     * Lấy toàn bộ danh sách dự án HOT.
     *
     * @return {@link ApiResponse} chứa danh sách toàn bộ {@link ProjectResponse} có {@code hot = true}
     */
    @GetMapping("/hot")
    public ApiResponse<List<ProjectResponse>> hot() {
        return ApiResponse.ok(projectService.findAllHot(), messages.get("success.project.hot"));
    }
}
