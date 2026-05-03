package org.example.ai_interview.common.annotation;

import com.fasterxml.jackson.annotation.JacksonAnnotationsInside;
import java.lang.annotation.*;

/*
 * 数据脱敏注解。
 *
 * CTO 视角：
 * 标注在 DTO 字段上，由 DataMaskSerializer 在序列化时自动脱敏。
 */
@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
@JacksonAnnotationsInside
@com.fasterxml.jackson.databind.annotation.JsonSerialize(using = DataMaskSerializer.class)
public @interface DataMask {

    /*
     * 脱敏类型。
     */
    MaskType value() default MaskType.DEFAULT;

    /*
     * 脱敏类型枚举。
     */
    enum MaskType {
        /* 手机号脱敏：138****1234 */
        PHONE,
        /* 邮箱脱敏：t***@example.com */
        EMAIL,
        /* 身份证脱敏：110***********1234 */
        ID_CARD,
        /* 姓名脱敏：*三 */
        NAME,
        /* 默认脱敏：保留前后各2位 */
        DEFAULT
    }
}
