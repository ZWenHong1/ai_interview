package org.example.ai_interview.speech.asr.dto;

import lombok.Data;

/*
 * ASR 语音识别请求 DTO。
 */
@Data
public class AsrRecognizeRequest {

    private String language;
    private String audioUrl;
}
