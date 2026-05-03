package org.example.ai_interview.speech.asr;

import org.example.ai_interview.audit.application.AuditLogApplicationService;
import org.example.ai_interview.common.security.SecurityUtils;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

/*
 * ASR 语音识别应用服务。
 *
 * CTO 视角：
 * 语音识别是独立业务能力，支持实时流式识别候选人回答。
 */
@Service
public class AsrApplicationService {

    private final AsrGateway asrGateway;
    private final AuditLogApplicationService auditLogApplicationService;

    public AsrApplicationService(AsrGateway asrGateway, AuditLogApplicationService auditLogApplicationService) {
        this.asrGateway = asrGateway;
        this.auditLogApplicationService = auditLogApplicationService;
    }

    /*
     * 识别音频流。
     *
     * @param audioStream 音频数据流
     * @param language 语言代码
     * @return 识别结果流
     */
    public Flux<String> recognize(Flux<byte[]> audioStream, String language) {
        auditLogApplicationService.record(
                SecurityUtils.currentUsername(),
                SecurityUtils.currentRole(),
                "RECOGNIZE",
                "ASR",
                null,
                "语音识别"
        );
        return asrGateway.recognize(audioStream, language);
    }

    /*
     * 识别音频字节数组。
     *
     * @param audioData 音频数据
     * @param language 语言代码
     * @return 识别结果
     */
    public String recognizeSync(byte[] audioData, String language) {
        auditLogApplicationService.record(
                SecurityUtils.currentUsername(),
                SecurityUtils.currentRole(),
                "RECOGNIZE",
                "ASR",
                null,
                "语音识别"
        );
        return asrGateway.recognizeSync(audioData, language);
    }
}
