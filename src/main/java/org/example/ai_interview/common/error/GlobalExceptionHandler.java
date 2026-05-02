package org.example.ai_interview.common.error;

import org.example.ai_interview.common.api.ApiResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/*
 * 全局异常处理器。
 *
 * CTO 视角：
 * 对外接口必须返回统一错误结构，避免底层实现细节泄漏到客户端。
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /*
     * 处理业务异常。
     *
     * @param exception 业务异常
     * @return 统一错误响应
     */
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ApiResponse<Void>> handleBusinessException(BusinessException exception) {
        /* 将业务异常转换成统一 API 错误响应。 */
        return ResponseEntity.status(exception.getHttpStatus())
                .body(new ApiResponse<>(exception.getCode(), exception.getMessage(), null));
    }
}
