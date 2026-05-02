package org.example.ai_interview.common.error;

import org.springframework.http.HttpStatus;

/*
 * 统一业务异常。
 *
 * CTO 视角：
 * 业务错误必须结构化，不能把底层 SDK 异常原样透给前端。
 */
public class BusinessException extends RuntimeException {

    /*
     * 业务错误码。
     *
     * 说明：
     * 前端、Workbench 和调用方依赖此字段稳定识别错误类型。
     */
    private final String code;

    /*
     * HTTP 状态码。
     *
     * 说明：
     * 用于表达错误类别，例如参数错误、资源不存在、上游能力不可用。
     */
    private final HttpStatus httpStatus;

    /*
     * 构造业务异常。
     *
     * @param code 业务错误码
     * @param message 业务错误信息
     * @param httpStatus HTTP 状态码
     */
    public BusinessException(String code, String message, HttpStatus httpStatus) {
        super(message);
        this.code = code;
        this.httpStatus = httpStatus;
    }

    /*
     * 获取业务错误码。
     *
     * @return 业务错误码
     */
    public String getCode() {
        /* 返回业务错误码。 */
        return code;
    }

    /*
     * 获取 HTTP 状态码。
     *
     * @return HTTP 状态码
     */
    public HttpStatus getHttpStatus() {
        /* 返回状态码。 */
        return httpStatus;
    }
}
