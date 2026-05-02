package org.example.ai_interview.speech.interfaces;

import org.example.ai_interview.common.api.ApiResponse;
import org.example.ai_interview.speech.application.TtsVoiceApplicationService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/*
 * TTS 音色 REST 接口。
 *
 * CTO 视角：
 * 候选人端需要读取音色目录，运营端后续会维护音色上下架和试听资源。
 */
@RestController
public class TtsVoiceController {

    /*
     * TTS 音色应用服务。
     *
     * 说明：
     * 当前提供演示数据，后续接入语音配置表和供应商能力。
     */
    private final TtsVoiceApplicationService ttsVoiceApplicationService;

    /*
     * 构造 TTS 音色接口。
     *
     * @param ttsVoiceApplicationService TTS 音色应用服务
     */
    public TtsVoiceController(TtsVoiceApplicationService ttsVoiceApplicationService) {
        /* 保存应用服务依赖。 */
        this.ttsVoiceApplicationService = ttsVoiceApplicationService;
    }

    /*
     * 查询 TTS 音色列表。
     *
     * @return 统一响应
     */
    @GetMapping("/api/v1/speech/tts-voices")
    public ApiResponse<List<Map<String, Object>>> listVoices() {
        /* 委托 speech application 层查询音色目录。 */
        return ApiResponse.success(ttsVoiceApplicationService.listVoices());
    }
}
