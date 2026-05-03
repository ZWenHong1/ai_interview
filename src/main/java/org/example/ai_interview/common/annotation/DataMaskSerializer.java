package org.example.ai_interview.common.annotation;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;

import java.io.IOException;

/*
 * 数据脱敏序列化器。
 *
 * CTO 视角：
 * 根据 DataMask 注解的类型，对字段值进行脱敏处理。
 */
public class DataMaskSerializer extends JsonSerializer<String> {

    private DataMask.MaskType maskType;

    public DataMaskSerializer() {
    }

    public DataMaskSerializer(DataMask.MaskType maskType) {
        this.maskType = maskType;
    }

    @Override
    public void serialize(String value, JsonGenerator gen, SerializerProvider serializers) throws IOException {
        if (value == null || value.isBlank()) {
            gen.writeString(value);
            return;
        }

        /* 如果没有设置脱敏类型，使用默认脱敏 */
        DataMask.MaskType type = maskType != null ? maskType : DataMask.MaskType.DEFAULT;

        gen.writeString(switch (type) {
            case PHONE -> maskPhone(value);
            case EMAIL -> maskEmail(value);
            case ID_CARD -> maskIdCard(value);
            case NAME -> maskName(value);
            case DEFAULT -> maskDefault(value);
        });
    }

    /*
     * 手机号脱敏：138****1234
     */
    private String maskPhone(String phone) {
        if (phone == null || phone.length() < 7) {
            return phone;
        }
        return phone.substring(0, 3) + "****" + phone.substring(phone.length() - 4);
    }

    /*
     * 邮箱脱敏：t***@example.com
     */
    private String maskEmail(String email) {
        if (email == null || !email.contains("@")) {
            return email;
        }
        int atIndex = email.indexOf("@");
        if (atIndex <= 1) {
            return email;
        }
        return email.substring(0, 1) + "***" + email.substring(atIndex);
    }

    /*
     * 身份证脱敏：110***********1234
     */
    private String maskIdCard(String idCard) {
        if (idCard == null || idCard.length() < 8) {
            return idCard;
        }
        return idCard.substring(0, 3) + "***********" + idCard.substring(idCard.length() - 4);
    }

    /*
     * 姓名脱敏：*三
     */
    private String maskName(String name) {
        if (name == null || name.length() < 2) {
            return name;
        }
        return "*" + name.substring(1);
    }

    /*
     * 默认脱敏：保留前后各2位
     */
    private String maskDefault(String value) {
        if (value == null || value.length() <= 4) {
            return value;
        }
        int maskLength = value.length() - 4;
        StringBuilder mask = new StringBuilder();
        mask.append(value, 0, 2);
        for (int i = 0; i < maskLength; i++) {
            mask.append("*");
        }
        mask.append(value.substring(value.length() - 2));
        return mask.toString();
    }
}
