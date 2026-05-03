package org.example.ai_interview.speech.tts;

import org.example.ai_interview.audit.application.AuditLogApplicationService;
import org.example.ai_interview.common.security.SecurityUtils;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

/*
 * TTS 语音合成应用服务。
 *
 * CTO 视角：
 * 语音合成是独立业务能力，支持实时流式返回音频数据。
 */
@Service
public class TtsApplicationService {

    private final TtsGateway ttsGateway;
    private final AuditLogApplicationService auditLogApplicationService;

    public TtsApplicationService(TtsGateway ttsGateway, AuditLogApplicationService auditLogApplicationService) {
        this.ttsGateway = ttsGateway;
        this.auditLogApplicationService = auditLogApplicationService;
    }

    /*
     * 合成语音。
     *
     * @param text 文本内容
     * @param voiceId 音色 ID
     * @return 音频数据流
     */
    public Flux<byte[]> synthesize(String text, String voiceId) {
        auditLogApplicationService.record(
                SecurityUtils.currentUsername(),
                SecurityUtils.currentRole(),
                "SYNTHESIZE",
                "TTS",
                null,
                "语音合成: " + (text.length() > 50 ? text.substring(0, 50) + "..." : text)
        );
        return ttsGateway.synthesize(text, voiceId);
    }
}
