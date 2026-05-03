package org.example.ai_interview.speech.tts;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.example.ai_interview.common.api.ApiResponse;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

/*
 * TTS 语音合成 REST 接口。
 *
 * CTO 视角：
 * 语音合成接口支持流式返回音频数据，用于面试过程中的实时语音播放。
 */
@Tag(name = "TTS 语音合成", description = "文本转语音合成服务")
@RestController
@RequestMapping("/api/v1/speech/tts")
public class TtsController {

    private final TtsApplicationService ttsApplicationService;

    public TtsController(TtsApplicationService ttsApplicationService) {
        this.ttsApplicationService = ttsApplicationService;
    }

    @Operation(summary = "合成语音", description = "将文本转换为语音音频流")
    @PostMapping(path = "/synthesize", produces = MediaType.APPLICATION_OCTET_STREAM_VALUE)
    public Flux<byte[]> synthesize(
            @Parameter(description = "要合成的文本") @RequestParam @org.springframework.validation.annotation.Validated String text,
            @Parameter(description = "音色 ID，默认 alloy") @RequestParam(defaultValue = "alloy") String voiceId
    ) {
        return ttsApplicationService.synthesize(text, voiceId);
    }

    @Operation(summary = "使用 SSML 合成语音", description = "使用 SSML 标记语言合成语音")
    @PostMapping(path = "/synthesize.ssml", produces = MediaType.APPLICATION_OCTET_STREAM_VALUE)
    public Flux<byte[]> synthesizeWithSsml(
            @Parameter(description = "SSML 标记内容") @RequestBody @org.springframework.validation.annotation.Validated String ssml,
            @Parameter(description = "音色 ID，默认 alloy") @RequestParam(defaultValue = "alloy") String voiceId
    ) {
        return ttsApplicationService.synthesize(ssml, voiceId);
    }
}
