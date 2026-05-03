package org.example.ai_interview.speech.tts.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/*
 * TTS 语音合成请求 DTO。
 */
@Data
public class TtsSynthesizeRequest {

    @NotBlank(message = "text 不能为空")
    private String text;

    private String voiceId;
    private String responseFormat;
}
