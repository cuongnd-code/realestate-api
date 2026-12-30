package com.api.config;

import io.swagger.v3.oas.models.Operation;
import io.swagger.v3.oas.models.responses.ApiResponse;
import io.swagger.v3.oas.models.responses.ApiResponses;
import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Cấu hình Swagger/OpenAPI tập trung, tự động gắn mã lỗi chung theo điều kiện của từng endpoint. */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenApiCustomizer globalResponsesCustomizer() {
        return openApi -> {
            if (openApi.getPaths() == null) {
                return;
            }
            openApi.getPaths().forEach((path, pathItem) ->
                    pathItem.readOperations().forEach(operation -> applyDefaultResponses(path, operation)));
        };
    }

    private void applyDefaultResponses(String path, Operation operation) {
        ApiResponses responses = operation.getResponses();
        boolean hasInput = operation.getRequestBody() != null
                || (operation.getParameters() != null && !operation.getParameters().isEmpty());
        if (hasInput) {
            responses.addApiResponse("400", new ApiResponse().description("Dữ liệu đầu vào không hợp lệ"));
        }
        if (!path.startsWith("/api/auth/")) {
            responses.addApiResponse("401", new ApiResponse().description("Chưa đăng nhập hoặc token hết hạn"));
            responses.addApiResponse("403", new ApiResponse().description("Không có quyền truy cập"));
        }
        responses.addApiResponse("500", new ApiResponse().description("Lỗi hệ thống"));
    }
}
