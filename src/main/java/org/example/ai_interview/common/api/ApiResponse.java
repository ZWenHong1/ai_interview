package org.example.ai_interview.common.api;

/*
 * 统一 API 响应结构。
 *
 * CTO 视角：
 * 所有接口都必须使用稳定的响应外壳，前端、Workbench、网关和日志系统才能统一处理成功与失败。
 */
public record ApiResponse<T>(

        /*
         * 业务状态码。
         *
         * 说明：
         * HTTP 状态码表达传输结果，code 表达业务结果。
         */
        String code,

        /*
         * 业务提示信息。
         *
         * 说明：
         * 成功时固定为 success，失败时给出可读的业务错误说明。
         */
        String message,

        /*
         * 响应数据。
         *
         * 说明：
         * data 只承载业务数据，不混入分页状态之外的协议字段。
         */
        T data
) {

    /*
     * 创建成功响应。
     *
     * @param data 响应数据
     * @return 统一成功响应
     * @param <T> 响应数据类型
     */
    public static <T> ApiResponse<T> success(T data) {
        /* 成功响应统一使用 SUCCESS，避免每个接口自行定义成功码。 */
        return new ApiResponse<>("SUCCESS", "success", data);
    }
}
