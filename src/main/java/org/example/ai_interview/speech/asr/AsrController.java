package org.example.ai_interview.speech.asr;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.example.ai_interview.common.api.ApiResponse;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import reactor.core.publisher.Flux;

import java.util.Map;

/*
 * ASR 语音识别 REST 接口。
 *
 * CTO 视角：
 * 语音识别接口支持音频上传和实时流式识别，用于面试过程中的候选人语音回答识别。
 */
@Tag(name = "ASR 语音识别", description = "语音转文本识别服务")
@RestController
@RequestMapping("/api/v1/speech/asr")
public class AsrController {

    private final AsrApplicationService asrApplicationService;

    public AsrController(AsrApplicationService asrApplicationService) {
        this.asrApplicationService = asrApplicationService;
    }

    @Operation(summary = "识别音频文件", description = "上传音频文件进行语音识别")
    @PostMapping(path = "/recognize", produces = MediaType.APPLICATION_JSON_VALUE)
    public ApiResponse<Map<String, String>> recognize(
            @Parameter(description = "音频文件") @RequestParam("file") MultipartFile file,
            @Parameter(description = "语言代码，默认 zh") @RequestParam(defaultValue = "zh") String language
    ) throws Exception {
        String text = asrApplicationService.recognizeSync(file.getBytes(), language);
        return ApiResponse.success(Map.of("text", text));
    }

    @Operation(summary = "流式识别音频", description = "实时流式识别音频数据")
    @PostMapping(path = "/recognize.stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> recognizeStream(
            @Parameter(description = "音频数据流") @RequestBody Flux<byte[]> audioStream,
            @Parameter(description = "语言代码，默认 zh") @RequestParam(defaultValue = "zh") String language
    ) {
        return asrApplicationService.recognize(audioStream, language);
    }
}
